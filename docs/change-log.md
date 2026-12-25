# Change Log

Records changes to requirements, scope, and process policies. Code changes are tracked in Git; this log captures the *decisions*.

**Types:** `Requirement` · `Scope` · `Policy` · `Exception`
**Status:** `Proposed` · `Approved` · `Rejected` · `Implemented`

| ID | Date | Type | Description | Reason / Source | Affected items | Requested by | Approved by | Status |
|---|---|---|---|---|---|---|---|---|
| CH-001 | 2026-12-16 | Requirement | The reopening window is 3 business days instead of 7 days | Interview Q6 | REQ-06, #9 | Client representative | Client representative | Approved |
| CH-002 | 2026-12-16 | Requirement | A technician can assign a ticket only to themselves. Only a supervisor can assign to others and reassign | Interview Q2 | REQ-02, #5 | Client representative | Client representative | Approved |
| CH-003 | 2026-12-16 | Requirement | Deadlines have fixed values and are counted in working hours without the lunch break. Critical is counted 24/7 | Interview F2, F3, F5, F14 | REQ-03, REQ-09, #6 | Client representative | Client representative | Approved |
| CH-004 | 2026-12-16 | Requirement | Classifying a closed ticket returns 409 instead of 400. This changes an implemented rule | Same error code for all state conflicts, PR #11 review | REQ-04, #8 | Okay Sezer | Cemil Koca (PR #15 review) | Approved |
| CH-005 | 2026-12-16 | Scope | Statistics per building, user satisfaction, monthly average and automatic alerts are not in the first version | Interview Q10, F4, F7 | REQ-07, #10 | Okay Sezer | Client representative | Approved |
| CH-006 | 2026-12-17 | Requirement | Three points of ticket assignment are now clear: a technician ID is checked only for its format (400), a missing user ID gives 403, and simultaneous changes are tested in unit and integration tests | Independent requirement review | REQ-02, REQ-15, AS-6, #5 | Student from another team | Cemil Koca (PR #18 review) | Implemented |
| CH-007 | 2026-12-17 | Requirement | A raised priority counts from the moment of the change and never moves the deadline later. A lowered priority never moves it earlier (added after the PR #19 review). A passed deadline does not move. Before, every priority change was counted from the first classification, so a ticket raised to Critical could be overdue at once | Independent requirement review, PR #19 review, interview F15 to F17 | REQ-03, TD-8, EC-22, #6 | Student from another team, Cemil Koca | Client representative (2026-12-17) | Approved |
| CH-008 | 2026-12-18 | Requirement | Replace final-priority accounting with per-interval credit. Freeze remaining time and risk during holds and show held status separately. | Avoid retroactive weekend credit (2 h vs 65 h), F18, F21 | REQ-07, REQ-10, REQ-12, #8, #10 | Independent reviewer, Cemil Koca | Client representative | Approved |
| CH-009 | 2026-12-18 | Requirement | Require classification before work but not assignment, a 15–2,000 character note on both resolution paths and recorded reasons for holds and supervisor closure. | Prevent unexplained delays and early closure, F19, F20, F24–F26 | REQ-02, REQ-05, REQ-14, #8 | Independent reviewer, Cemil Koca | Client representative | Approved |
| CH-010 | 2026-12-18 | Requirement | Use the same local time after three business days, even for weekend resolutions. Close within ten minutes after expiry. | Keep reopening independent of job timing, F22, F23 | REQ-06, REQ-11, #8, #9 | Independent reviewer, Cemil Koca | Client representative | Approved |
| CH-011 | 2026-12-19 | Requirement | On a priority downgrade, recalculate all hold intervals in the current SLA cycle using the new priority’s calendar, including the current hold up to the change. The CH-007 deadline floor and CH-008 rule for raises still apply. | [Client decision on DEF-006](https://github.com/ckaemm/it-helpdesk-workflow/issues/8#issuecomment-7860963534) | REQ-03, REQ-10, #8, TDD-015 | Okay Sezer (PR #20 review) | Recep Göktuğ Avcı | Implemented on PR #20 |
| CH-012 | 2026-12-25 | Policy | The author tells the group when a PR is ready. The reviewer looks at it on the same day, and a review comes before new work | 7 of 19 PRs waited more than 12 hours for the first review, see [EV-008](evidence-index.md#process-improvements-26) | Kanban policies section 6, #26 | Okay Sezer | Okay Sezer (proposal), Recep Göktuğ Avcı ([#26](https://github.com/ckaemm/it-helpdesk-workflow/issues/26#issuecomment-8037246209)), Cemil Koca ([#26](https://github.com/ckaemm/it-helpdesk-workflow/issues/26#issuecomment-8060436492)) | Approved |
| CH-013 | 2026-12-25 | Policy | Every commit on main keeps its own CI run | The run of `c786893` was cancelled by the next merge on 21 December, see [EV-008](evidence-index.md#process-improvements-26) | Kanban policies section 6, `ci.yml`, #26 | Okay Sezer | Okay Sezer (proposal), Recep Göktuğ Avcı ([#26](https://github.com/ckaemm/it-helpdesk-workflow/issues/26#issuecomment-8037246209)), Cemil Koca ([#26](https://github.com/ckaemm/it-helpdesk-workflow/issues/26#issuecomment-8060436492)) | Implemented in PR #28, before the decision |
| CH-014 | 2026-12-25 | Requirement | Escalate an overdue `HIGH` or `CRITICAL` ticket to the supervisor once and save the time (REQ-16). Before, an overdue ticket was only shown as breached on the dashboard | Interview Q8, planned as a later change in F7 | REQ-16, REQ-07, #45 | Client representative (Q8) | Waiting for the client's answer to the detailed rules in #45 | Proposed |

## Notes

See [round 7](elicitation.md#27-round-7) for the source of CH-008 through CH-010. Approval records the client decision. Delivery is tracked separately in the [matrix](traceability-matrix.md).

- The client representative is role-played by a team member, see [elicitation.md](elicitation.md).
- CH-001 to CH-003 change the first requirements in the [proposal](proposal.md) and the first versions of the issues. No code existed for these rules, so no tests had to change.
- CH-004 changes the 400 response from PR #11 to 409. [TDD-010](tdd-evidence.md#tdd-010--closed-ticket-classification-2026-12-18) records the replaced assertion, failure and branch regression run. It was merged into main with PR #20.
- The escalation policy is CH-014. The automatic priority is still a planned change (SRS section 11) and gets its own entry when the work starts.
