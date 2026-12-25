# Kanban Policies

These policies are explicit agreements of the team. They are reviewed at each flow review and changes are recorded in `docs/change-log.md`.

## 1. Workflow

```
Backlog -> Ready -> In Progress [WIP: 2] -> Review [WIP: 2] -> Done
```

The board is maintained in GitHub Projects. WIP limits apply to the whole team, not per person.

### What a work item represents

A work item is a single GitHub issue describing **one small, independently reviewable increment of value**: a user-visible behaviour, a business rule, or a necessary technical/documentation task. Each item:

- has an ID (`#<issue-number>`) and, where applicable, references a requirement ID (e.g. `REQ-03`);
- is small enough to move from `In Progress` to `Done` within roughly 1–3 working days;
- is labelled by type: `feature`, `rule`, `defect`, `tech`, `docs`.

Large items are split before they enter `Ready`.

## 2. Column Entry and Exit Criteria

| Column | Entry criteria | Exit criteria |
|---|---|---|
| **Backlog** | Any idea, request or defect captured as an issue | Item is refined (see Ready entry) |
| **Ready** | Clear title and description; acceptance criteria written as testable statements; linked requirement ID (if applicable); size small enough per §1; dependencies known; ordered by priority | A member pulls it and capacity exists in `In Progress` |
| **In Progress** (WIP 2) | WIP limit not exceeded; assignee(s) set; feature branch created | Acceptance criteria implemented test-first; all tests pass locally; PR opened and linked to the issue |
| **Review** (WIP 2) | PR open against `main`; CI running or green; reviewer requested | CI green; required approvals obtained (§6); review comments resolved; PR merged |
| **Done** | PR merged to `main`; issue closed; evidence docs updated (traceability, TDD evidence where applicable) | — |

**TDD occurs inside `In Progress`.** There is no separate testing column: writing the failing test, making it pass and refactoring are part of the same activity. An item cannot leave `In Progress` without its tests.

## 3. Blocked Work

- A blocked item stays in its current column and is marked with the `blocked` label and a comment stating **the reason, the date, and what is needed to unblock**.
- Blocked items still count toward the WIP limit. This makes blockers costly and visible.
- Unblocking takes priority over pulling new work. Any member who can help should do so before starting something new.
- An item blocked for more than 2 working days is raised with the Kanban flow lead and, if it depends on the client, escalated to the supervisor role.

## 4. WIP Limit Breach

A WIP limit may only be exceeded consciously, never by accident. When a breach occurs:

1. The member causing the breach adds a comment to the board/issue explaining why.
2. At the next flow review (or within 1 working day), the team inspects the cause: oversized item, blocker, review bottleneck, or urgent defect.
3. The team records the outcome and any corrective action (split item, swarm on review, adjust policy) in `docs/change-log.md` if a policy changes.

Repeated breaches in the same column are treated as a signal that the limit or the work item size needs adjustment.

## 5. Flow Metrics

| Metric | Definition | Measurement |
|---|---|---|
| **Cycle time** | Elapsed time from the item's **entry into `In Progress`** to its **entry into `Done`** | Calendar days, recorded per item |
| **Throughput** | Number of items reaching `Done` per week | Counted weekly |
| **Work item age** | Elapsed time since an item entered `In Progress`, for items not yet `Done` | Checked at each flow review; items older than 3 working days are discussed |

Time in `Backlog` and `Ready` is excluded from cycle time. Metrics are recorded in `docs/evidence-index.md` (or a linked sheet) for use in retrospectives.

## 6. Git Collaboration and Review Policy

### Branching

- `main` is always releasable and is protected.
- Work happens on **short-lived feature branches** created from `main`, named with the issue and, where relevant, requirement ID:
  - `feature/12-REQ-03-sla-deadline`
  - `fix/27-reopen-window`
  - `docs/5-kanban-policies`
- Branches should live no longer than the item's time in `In Progress` + `Review` and are deleted after merge.
- Representative TDD Red revisions are preserved using Git tags (e.g. `tdd-red-01`) so attributable failure commits remain accessible even after feature branches are deleted.

### Pull requests

- **A pull request is mandatory** for every change to `main`. Direct pushes to `main` are not allowed.
- The PR title references the issue ID; the description states what changed, which requirement/acceptance criteria it covers, and how it was tested.
- **Passing CI checks are required** before merge.
- Every commit on `main` keeps its own CI run. A later merge must not cancel it (CH-013).

### Review

- At least **1 approval from a team member other than the author** is required.
- The author tells the group when a PR is ready for review. The reviewer looks at it **on the same day**, and a review comes before new work (CH-012).
- For **paired work**, the reviewer must be the **third member** who did not participate in the pairing.
- Review comments must address at least one of: **behaviour, requirements, tests, or maintainability**. Approvals without any substantive comment or explicit statement of what was checked are not accepted ("LGTM" alone is insufficient).
- The author resolves or responds to every comment before merge.

### Emergency exception

If `main` is broken or a blocking defect prevents demo/delivery and no reviewer is available within a reasonable time (e.g. 4 hours before a deadline):

1. The author may merge with green CI and no approval.
2. The PR is labelled `emergency` with a justification.
3. A retrospective review is completed by another member within 1 working day; any findings become new issues.
4. The exception is logged in `docs/change-log.md`.

## 7. Definition of Done

### Code complete (item level)

An item is **Done** when all of the following hold:

- [ ] Acceptance criteria are met and demonstrated by automated tests.
- [ ] Tests were written test-first for business rules; TDD evidence recorded where required.
- [ ] `mvn clean verify` passes locally and in CI.
- [ ] Code reviewed and approved per §6; all comments resolved.
- [ ] Merged to `main` via PR; feature branch deleted.
- [ ] Traceability matrix updated (requirement → code → test).
- [ ] No known defects introduced; any found are logged in `docs/defect-log.md`.

### Release ready (increment level)

A set of Done items forms a **release-ready increment** only when additionally:

- [ ] `docker compose up --build` starts the system from a clean checkout and `/health` reports `UP`.
- [ ] Coverage report generated and reviewed; no significant untested business rules.
- [ ] End-to-end scenario(s) for the included capabilities demonstrated against the running system.
- [ ] README and configuration (`.env.example`) reflect the current state.
- [ ] Client review held; feedback and any scope change recorded in `docs/change-log.md`.
- [ ] Open defects for included capabilities are either fixed or explicitly accepted by the supervisor role.
- [ ] Release is tagged on `main` and listed in `docs/evidence-index.md`.
