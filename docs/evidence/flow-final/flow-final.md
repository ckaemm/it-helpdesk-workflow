# Final flow calculation — card level

Data: `ProjectV2ItemStatusChangedEvent` items of every issue on the [board](https://github.com/users/ckaemm/projects/1), fetched through the GitHub GraphQL API at **2026-12-28 18:25:07 UTC** (the cutoff). Raw responses are in `raw/`, the ordered transitions in `transitions.csv`, the per-card numbers in `cards.csv`. `python flow_calc.py` rebuilds this file from `raw/`. All times are UTC unless stated; weeks are Monday–Sunday in Istanbul time, by Done date.

## Definitions

- **Elapsed**: first entry into In Progress → last entry into Done. Calendar time, nights and weekends included.
- **Active**: time the card was in In Progress or Review. It leaves out periods after a return to Backlog or Ready. It differs from Elapsed only for #6 and #9.
- **Review share**: time in Review ÷ Active.
- **Delivered**: reached Done and closed as completed. #39 was closed as not planned and is left out. #27 is still open.
- These are board-state durations, not hours worked.

## 1. Cards

| Issue | Owner | First In Progress | First Review | Done | Elapsed | Active | In Review | Review share | Note |
|---|---|---|---|---|---|---|---|---|---|
| #1 | OkaySezer | 12-16 17:07:37 | 12-16 17:07:45 | 12-16 18:44:23 | 1 h 37 min | 1 h 37 min | 1 h 37 min | 100% |  |
| #2 | OkaySezer | 12-16 17:07:49 | 12-16 18:48:36 | 12-16 18:58:05 | 1 h 50 min | 1 h 50 min | 0 h 09 min | 9% |  |
| #3 | ckaemm | 12-15 19:57:45 | 12-15 20:02:45 | 12-16 09:45:59 | 13 h 48 min | 13 h 48 min | 13 h 43 min | 99% |  |
| #4 | ckaemm | 12-16 14:17:39 | 12-16 14:21:45 | 12-16 18:27:21 | 4 h 10 min | 4 h 10 min | 4 h 06 min | 98% |  |
| #5 | OkaySezer | 12-17 12:43:10 | 12-17 14:43:51 | 12-17 15:20:36 | 2 h 37 min | 2 h 37 min | 0 h 37 min | 23% |  |
| #6 | OkaySezer | 12-17 12:43:11 | 12-17 17:29:13 | 12-17 18:33:38 | 5 h 50 min | 1 h 08 min | 0 h 55 min | 80% | 1 return(s) to Backlog/Ready; 1× Review → In Progress |
| #8 | ckaemm | 12-18 08:27:45 | 12-18 08:58:31 | 12-21 16:00:50 | 79 h 33 min | 79 h 33 min | 79 h 02 min | 99% |  |
| #9 | OkaySezer | 12-21 16:10:13 | 12-22 17:46:49 | 12-23 09:23:50 | 41 h 14 min | 16 h 29 min | 15 h 37 min | 95% | 1 return(s) to Backlog/Ready |
| #10 | OkaySezer | 12-21 16:10:22 | 12-21 16:17:46 | 12-21 19:04:40 | 2 h 54 min | 2 h 54 min | 2 h 47 min | 96% |  |
| #13 | ckaemm | 12-16 18:24:51 | 12-16 18:35:29 | 12-17 14:35:14 | 20 h 10 min | 20 h 10 min | 20 h 00 min | 99% |  |
| #16 | ckaemm | 12-17 14:40:30 | 12-17 14:42:33 | 12-18 18:18:18 | 27 h 38 min | 27 h 38 min | 27 h 36 min | 100% |  |
| #21 | ckaemm | 12-20 20:30:36 | 12-20 20:31:13 | 12-21 16:00:52 | 19 h 30 min | 19 h 30 min | 19 h 30 min | 100% |  |
| #24 | ckaemm | 12-21 17:57:49 | — | 12-22 18:11:08 | 24 h 13 min | 24 h 13 min | 0 h 00 min | 0% | In Progress → Done, no Review entry |
| #25 | OkaySezer | 12-21 19:07:32 | 12-22 16:55:02 | 12-22 18:35:25 | 23 h 28 min | 23 h 28 min | 1 h 40 min | 7% |  |
| #26 | avcigoktugier | 12-24 15:04:16 | 12-25 00:16:20 | 12-26 13:16:59 | 46 h 13 min | 46 h 13 min | 8 h 21 min | 18% | 1× Review → In Progress |
| #27 | — | 12-26 13:18:07 | — | — | 53 h 07 min | 21 h 18 min | 0 h 00 min | — | 1 return(s) to Backlog/Ready; open; age at cutoff, now in In Progress |
| #30 | OkaySezer | 12-22 17:49:42 | 12-23 09:32:05 | 12-24 14:29:28 | 44 h 40 min | 44 h 40 min | 28 h 57 min | 65% |  |
| #35 | avcigoktugier | 12-24 14:31:57 | 12-24 14:40:30 | 12-24 14:58:54 | 0 h 27 min | 0 h 27 min | 0 h 18 min | 68% |  |
| #36 | OkaySezer | 12-24 14:29:34 | 12-24 14:31:52 | 12-24 14:53:38 | 0 h 24 min | 0 h 24 min | 0 h 22 min | 90% |  |
| #38 | ckaemm | 12-25 09:14:17 | 12-25 09:17:24 | 12-25 18:32:53 | 9 h 19 min | 9 h 19 min | 9 h 15 min | 99% |  |
| #39 | OkaySezer | 12-24 14:41:08 | — | — | — | 0 h 00 min | 0 h 00 min | — | 1 return(s) to Backlog/Ready; closed as not planned; not delivered |
| #42 | ckaemm | 12-25 19:07:33 | 12-26 18:18:58 | 12-27 16:23:16 | 45 h 16 min | 45 h 16 min | 21 h 40 min | 48% | 1× Review → In Progress |
| #45 | OkaySezer | 12-25 18:45:46 | 12-25 18:57:39 | 12-26 13:08:45 | 18 h 23 min | 18 h 23 min | 18 h 11 min | 99% |  |
| #49 | OkaySezer | — | 12-26 13:20:41 | 12-26 13:27:16 | n/a | 0 h 07 min | 0 h 07 min | 100% | entered the board in Review; no In Progress entry |

## 2. Totals

| Group | Delivered | Elapsed mean | Elapsed median | Active mean | Active median | Review share (sum Review ÷ sum Active) |
|---|---|---|---|---|---|---|
| All | 22 | 20 h 38 min (n=21) | 18 h 23 min | 18 h 22 min (n=22) | 15 h 09 min | 68% |
| Week of 2026-12-14 | 8 | 9 h 43 min (n=8) | 5 h 00 min | 9 h 07 min (n=8) | 3 h 24 min | 94% |
| Week of 2026-12-21 | 14 | 27 h 21 min (n=13) | 23 h 28 min | 23 h 38 min (n=14) | 18 h 57 min | 62% |

n for Elapsed is one lower than Delivered where a card has no In Progress entry (#49).

Longest delivered card: #8, Active 79 h 33 min, of which 79 h 02 min in Review.

## 3. Check against the 20 December snapshot

Replaying only the events up to 2026-12-20 20:27:54 UTC gives 8 cards in Done (#1, #2, #3, #4, #5, #6, #13, #16), Active mean **9 h 07 min**, Elapsed mean 9 h 43 min. The evidence index records 8 cards and 9 h 07 min, so that figure is the Active mean. The two means differ only through #6, which went back to Backlog for 4 h 42 min after its first In Progress entry.
Started and unfinished at that cutoff: #8, age 60 h 00 min (2.500 d), 59 h 29 min in Review.

## 4. WIP replay over the whole board history

- In Progress: limit 2, peak **2** (first reached 12-16 18:24:51).
- Review: limit 2, peak **2** (first reached 12-16 17:07:45).

No interval above a limit.

## 5. Limits of this calculation

- A card's In Progress entry is often seconds before its Review entry (the card was moved when the pull request was opened), so durations are lower bounds for the real work time.
- #24 has no Review entry, #49 was added to the board after the work was finished, and #26 and #42 went from Review back to In Progress.
- Events with the same second are ordered by their previous status; this does not change any duration by more than one second.
- The replay uses status events only. #39 was closed without a board move; its last recorded status is Ready, so it does not count toward WIP after 12-24 14:41:34.
