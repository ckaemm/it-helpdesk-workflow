"""Card-level flow calculation from GitHub Projects status-change events.

Input : raw/<issue>.json  (GraphQL timelineItems, ProjectV2ItemStatusChangedEvent)
Output: transitions.csv, cards.csv, flow-final.md
Usage : python flow_calc.py            (run inside this folder; Python 3.9+, no packages)
"""
import csv, glob, json, os, statistics
from datetime import datetime, timedelta, timezone
from zoneinfo import ZoneInfo

HERE = os.path.dirname(os.path.abspath(__file__))
IST = ZoneInfo("Europe/Istanbul")
ACTIVE = ("In Progress", "Review")
LIMIT = {"In Progress": 2, "Review": 2}
CUTOFF = datetime.fromisoformat(open(os.path.join(HERE, "raw", "FETCHED_AT.txt")).read().strip().replace("Z", "+00:00"))
SNAP = datetime(2026, 12, 20, 20, 27, 54, tzinfo=timezone.utc)   # 20 Dec 23:27:54 Istanbul, evidence-index snapshot


def ts(s): return datetime.fromisoformat(s.replace("Z", "+00:00"))


def hm(td):
    if td is None: return "n/a"
    m = int(round(td.total_seconds() / 60)); return f"{m // 60} h {m % 60:02d} min"


def load():
    cards = []
    for f in glob.glob(os.path.join(HERE, "raw", "*.json")):
        i = json.load(open(f, encoding="utf-8"))["data"]["repository"]["issue"]
        ev = [(ts(e["createdAt"]), e["previousStatus"] or "", e["status"] or "", e["actor"]["login"])
              for e in i["timelineItems"]["nodes"] if e["__typename"] == "ProjectV2ItemStatusChangedEvent"]
        assert i["timelineItems"]["totalCount"] <= 100
        ev.sort(key=lambda e: e[0])
        # events sharing one second are ordered so that each previousStatus continues the chain
        out, cur, pool = [], "", ev[:]
        while pool:
            same = [e for e in pool if e[0] == pool[0][0]]
            pick = next((e for e in same if e[1] == cur), same[0])
            pool.remove(pick); out.append(pick); cur = pick[2]
        cards.append({"n": i["number"], "title": i["title"], "state": i["state"], "reason": i["stateReason"],
                      "owner": ",".join(a["login"] for a in i["assignees"]["nodes"]), "ev": out})
    return sorted(cards, key=lambda c: c["n"])


def intervals(c, until):
    """[(status, start, end)] up to `until`; the last status stays open until `until`."""
    ev = [e for e in c["ev"] if e[0] <= until]
    return [(e[2], e[0], ev[k + 1][0] if k + 1 < len(ev) else until) for k, e in enumerate(ev)]


def measure(c, until):
    iv = intervals(c, until)
    done = [s for st, s, e in iv if st == "Done"]
    first_ip = next((s for st, s, e in iv if st == "In Progress"), None)
    first_active = next((s for st, s, e in iv if st in ACTIVE), None)
    end = done[-1] if done else until
    tin = {a: sum(((min(e, end) - s) for st, s, e in iv if st == a and s < end), timedelta()) for a in ACTIVE}
    return {"first_ip": first_ip, "first_review": next((s for st, s, e in iv if st == "Review"), None),
            "done": done[-1] if done else None,
            "elapsed": (end - first_ip) if first_ip else None,          # first In Progress entry -> Done (or cutoff)
            "active": tin["In Progress"] + tin["Review"] if first_active else None,  # time in In Progress + Review only
            "ip": tin["In Progress"], "rev": tin["Review"],
            "returns": sum(1 for k, (st, s, e) in enumerate(iv) if k and iv[k - 1][0] in ACTIVE and st in ("Backlog", "Ready")),
            "rework": sum(1 for k, (st, s, e) in enumerate(iv) if k and iv[k - 1][0] == "Review" and st == "In Progress"),
            "last": iv[-1][0] if iv else ""}


def wip_replay(cards, until):
    pts = sorted({e[0] for c in cards for e in c["ev"] if e[0] <= until})
    peak = {a: (0, None) for a in ACTIVE}; breaches = []; open_b = {}
    for k, t in enumerate(pts):
        nxt = pts[k + 1] if k + 1 < len(pts) else until
        for a in ACTIVE:
            ids = [c["n"] for c in cards if any(st == a and s <= t < e for st, s, e in intervals(c, until))]
            if len(ids) > peak[a][0]: peak[a] = (len(ids), t)
            if len(ids) > LIMIT[a]:
                if a in open_b and open_b[a]["ids"] == ids: open_b[a]["end"] = nxt
                else:
                    open_b[a] = {"col": a, "start": t, "end": nxt, "ids": ids}; breaches.append(open_b[a])
            else: open_b.pop(a, None)
    return peak, breaches


def stats(rows, key):
    v = [r[key] for r in rows if r[key] is not None]
    if not v: return "n/a", "n/a", 0
    sec = [x.total_seconds() for x in v]
    return hm(timedelta(seconds=statistics.mean(sec))), hm(timedelta(seconds=statistics.median(sec))), len(v)


def main():
    cards = load()
    with open(os.path.join(HERE, "transitions.csv"), "w", newline="", encoding="utf-8") as f:
        w = csv.writer(f); w.writerow(["issue", "utc", "istanbul", "from", "to", "actor"])
        for c in cards:
            for t, p, s, a in c["ev"]:
                w.writerow([c["n"], t.strftime("%Y-%m-%dT%H:%M:%SZ"), t.astimezone(IST).strftime("%Y-%m-%d %H:%M:%S"), p, s, a])

    rows = []
    for c in cards:
        m = measure(c, CUTOFF); m.update(n=c["n"], owner=c["owner"], state=c["state"], reason=c["reason"]); rows.append(m)
    delivered = [r for r in rows if r["done"] and r["reason"] == "COMPLETED"]
    for r in delivered:
        d = r["done"].astimezone(IST).date(); r["week"] = (d - timedelta(days=d.weekday())).isoformat()

    f = lambda t: t.strftime("%m-%d %H:%M:%S") if t else "—"
    with open(os.path.join(HERE, "cards.csv"), "w", newline="", encoding="utf-8") as fh:
        w = csv.writer(fh)
        w.writerow(["issue", "owner", "first_in_progress_utc", "first_review_utc", "done_utc", "elapsed_s", "active_s",
                    "in_progress_s", "review_s", "returns_to_backlog_ready", "review_to_in_progress", "done_week_istanbul"])
        for r in rows:
            s = lambda td: "" if td is None else int(td.total_seconds())
            w.writerow([r["n"], r["owner"], r["first_ip"] or "", r["first_review"] or "", r["done"] or "", s(r["elapsed"]),
                        s(r["active"]), s(r["ip"]), s(r["rev"]), r["returns"], r["rework"], r.get("week", "")])

    L = []; A = L.append
    A("# Final flow calculation — card level\n")
    A(f"Data: `ProjectV2ItemStatusChangedEvent` items of every issue on the [board](https://github.com/users/ckaemm/projects/1), "
      f"fetched through the GitHub GraphQL API at **{CUTOFF:%Y-%m-%d %H:%M:%S} UTC** (the cutoff). "
      "Raw responses are in `raw/`, the ordered transitions in `transitions.csv`, the per-card numbers in `cards.csv`. "
      "`python flow_calc.py` rebuilds this file from `raw/`. All times are UTC unless stated; weeks are Monday–Sunday in Istanbul time, by Done date.\n")
    A("## Definitions\n")
    A("- **Elapsed**: first entry into In Progress → last entry into Done. Calendar time, nights and weekends included.")
    A("- **Active**: time the card was in In Progress or Review. It leaves out periods after a return to Backlog or Ready. It differs from Elapsed only for #6 and #9.")
    A("- **Review share**: time in Review ÷ Active.")
    A("- **Delivered**: reached Done and closed as completed. #39 was closed as not planned and is left out. #27 is still open.")
    A("- These are board-state durations, not hours worked.\n")
    A("## 1. Cards\n")
    A("| Issue | Owner | First In Progress | First Review | Done | Elapsed | Active | In Review | Review share | Note |")
    A("|---|---|---|---|---|---|---|---|---|---|")
    for r in rows:
        note = []
        if r["returns"]: note.append(f"{r['returns']} return(s) to Backlog/Ready")
        if r["rework"]: note.append(f"{r['rework']}× Review → In Progress")
        if r["first_ip"] is None and r["done"]: note.append("entered the board in Review; no In Progress entry")
        if r["done"] and r["first_review"] is None: note.append("In Progress → Done, no Review entry")
        if r["reason"] == "NOT_PLANNED": note.append("closed as not planned; not delivered")
        if r["state"] == "OPEN": note.append(f"open; age at cutoff, now in {r['last']}")
        share = f"{100 * r['rev'] / r['active']:.0f}%" if r["active"] and r["done"] and r["reason"] == "COMPLETED" else "—"
        el = "—" if r["reason"] == "NOT_PLANNED" else hm(r["elapsed"])
        A(f"| #{r['n']} | {r['owner'] or '—'} | {f(r['first_ip'])} | {f(r['first_review'])} | {f(r['done'])} | {el} | {hm(r['active'])} | {hm(r['rev'])} | {share} | {'; '.join(note)} |")
    A("\n## 2. Totals\n")
    A("| Group | Delivered | Elapsed mean | Elapsed median | Active mean | Active median | Review share (sum Review ÷ sum Active) |")
    A("|---|---|---|---|---|---|---|")
    groups = [("All", delivered)] + [(f"Week of {w}", [r for r in delivered if r["week"] == w]) for w in sorted({r["week"] for r in delivered})]
    for name, g in groups:
        em, ed, en = stats(g, "elapsed"); am, ad, an = stats(g, "active")
        act = sum((r["active"] for r in g), timedelta()); rev = sum((r["rev"] for r in g), timedelta())
        A(f"| {name} | {len(g)} | {em} (n={en}) | {ed} | {am} (n={an}) | {ad} | {100 * rev / act:.0f}% |")
    A("\nn for Elapsed is one lower than Delivered where a card has no In Progress entry (#49).\n")
    lg = max(delivered, key=lambda r: r["active"])
    A(f"Longest delivered card: #{lg['n']}, Active {hm(lg['active'])}, of which {hm(lg['rev'])} in Review.\n")
    A("## 3. Check against the 20 December snapshot\n")
    snap = [dict(measure(c, SNAP), n=c["n"]) for c in cards]; sd = [r for r in snap if r["done"]]
    em, _, _ = stats(sd, "elapsed"); am, _, _ = stats(sd, "active")
    A(f"Replaying only the events up to 2026-12-20 20:27:54 UTC gives {len(sd)} cards in Done "
      f"({', '.join('#%d' % r['n'] for r in sd)}), Active mean **{am}**, Elapsed mean {em}. "
      "The evidence index records 8 cards and 9 h 07 min, so that figure is the Active mean. "
      "The two means differ only through #6, which went back to Backlog for 4 h 42 min after its first In Progress entry.")
    op = [r for r in snap if not r["done"] and r["first_ip"]]
    for r in op: A(f"Started and unfinished at that cutoff: #{r['n']}, age {hm(r['elapsed'])} ({r['elapsed'].total_seconds() / 86400:.3f} d), {hm(r['rev'])} in Review.")
    A("\n## 4. WIP replay over the whole board history\n")
    peak, br = wip_replay(cards, CUTOFF)
    for a in ACTIVE: A(f"- {a}: limit {LIMIT[a]}, peak **{peak[a][0]}** (first reached {peak[a][1]:%m-%d %H:%M:%S}).")
    if br:
        A("\nIntervals above the limit:\n\n| Column | From | To | Duration | Cards |\n|---|---|---|---|---|")
        for b in br: A(f"| {b['col']} | {b['start']:%m-%d %H:%M:%S} | {b['end']:%m-%d %H:%M:%S} | {hm(b['end'] - b['start'])} | {', '.join('#%d' % i for i in b['ids'])} |")
    else: A("\nNo interval above a limit.")
    A("\n## 5. Limits of this calculation\n")
    A("- A card's In Progress entry is often seconds before its Review entry (the card was moved when the pull request was opened), so durations are lower bounds for the real work time.")
    A("- #24 has no Review entry, #49 was added to the board after the work was finished, and #26 and #42 went from Review back to In Progress.")
    A("- Events with the same second are ordered by their previous status; this does not change any duration by more than one second.")
    A("- The replay uses status events only. #39 was closed without a board move; its last recorded status is Ready, so it does not count toward WIP after 12-24 14:41:34.")
    open(os.path.join(HERE, "flow-final.md"), "w", encoding="utf-8", newline="\n").write("\n".join(L) + "\n")


if __name__ == "__main__":
    main()
