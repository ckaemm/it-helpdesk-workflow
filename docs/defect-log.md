# Defect Log

**Severity:** `Critical` (blocks core workflow / data loss) · `Major` (rule violated, workaround exists) · `Minor` (cosmetic / low impact)
**Status:** `Open` · `In Progress` · `Fixed` · `Verified` · `Won't Fix`

| ID | Date found | Found by | Phase / How found | Requirement | Description | Steps to reproduce | Severity | Issue / PR | Regression test | Status | Date closed |
|---|---|---|---|---|---|---|---|---|---|---|---|
| DEF-001 | 2026-12-16 | Okay Sezer | Review (PR #7 boundary check) | REQ-01 | [Boundary/Validation] Submitting a title over 200 chars (or description > 2000, requesterId > 100) bypassed domain validation and triggered a database persistence error (HTTP 500) instead of HTTP 400. | `POST /api/tickets` with a 201-character title | Major | #3 / #7 | `TicketCreationTest#rejectsTitleExceedingMaxLength`, `TicketControllerIntegrationTest#rejectsTitleExceedingMaxLengthWithBadRequest` | Verified | 2026-12-16 |
| DEF-002 | 2026-12-16 | Okay Sezer | PR #11 review | REQ-04 | [Integration] Missing role returned 400 instead of 403. | PATCH an existing ticket at `/api/tickets/{id}/classify` with JSON `{"category":"NETWORK","priority":"HIGH"}` and omit `X-User-Role`. | Major | #4 / #11 | `TicketControllerIntegrationTest#rejectsClassificationWithoutRoleWithForbidden` (TDD-003) | Fixed | — |
| DEF-003 | 2026-12-16 | Cemil Koca | Local setup check | Deployment (#13) | [Configuration] Compose did not publish PostgreSQL for host Maven. The example password differed from the local default. | On `414c5b1`, start db and run `docker compose port db 5432`. No usable host endpoint is returned. | Major | #13 | [EV-004](evidence-index.md), README quick start | Fixed | — |
| DEF-004 | 2026-12-17 | Cemil Koca | PR #18 review | REQ-02, REQ-15 | [Validation] A fractional ticket version was accepted. The API returned 200 and assigned the ticket instead of returning 400. | On `0ced5dd`, send `{"technicianId":"tech-a","version":0.9}` to `PATCH /api/tickets/{id}/assign` as technician `tech-a` for a `NEW` ticket with version 0. | Major | #5 / #18 | `TicketAssignmentIntegrationTest#rejectsFractionalVersionWithoutChangingTicket` (TDD-006) | Fixed | — |
| DEF-005 | 2026-12-17 | Cemil Koca | PR #19 review | REQ-03 | [Business rule] Lowering the priority could move a future deadline into the past, so the ticket was overdue at once. | On `cca0c2e`, classify a ticket as `LOW` on Monday 2026-12-21 at 08:30, `HIGH` on Wednesday at 10:00 and `MEDIUM` on Wednesday at 11:00. The deadline becomes Tuesday at 17:30. | Major | #6 / #19 | `SlaPolicyTest#loweredPriorityNeverMovesTheDeadlineEarlier`, `TicketSlaIntegrationTest#keepsSavedDeadlineWhenRaisedPriorityIsLoweredAgain` (TDD-009) | Fixed | — |

## Root-cause notes

| Defect ID | Root cause | Preventive action |
|---|---|---|
| DEF-005 | The rule itself was incomplete. It was checked only with one priority change, not with several changes one after the other. Commit `f7aba36` keeps the later deadline. | Test rules about changes with a sequence of at least two changes in both directions. |
| DEF-004 | Jackson cuts decimal numbers when the target field is an integer, so 0.9 became 0 and passed the version check. The tests used only whole numbers. Commit `1ae433e` turns this conversion off for all requests. | Test every numeric request field with a missing, an old and a wrongly formatted value. |
| DEF-003 | The internal Docker network masked the missing host port. Compose and Maven loaded different configuration sources. | Publish the port on loopback, align defaults and verify both launch paths with a database write and read after configuration changes. Fix in `8ea860d`. |
| DEF-002 | Required header binding rejected the request before service authorization. Commit `d1ef9bd` lets the service handle absence. | Test missing, unknown and disallowed roles separately through HTTP. See EV-003 for local verification. |
| DEF-001 | JPA `@Column(length = ...)` constraints were declared on `Ticket` without matching max-length checks in `Ticket.create(...)`, allowing oversized values to reach the database layer. | Define explicit domain max-length constants mirroring every `@Column(length = ...)` constraint and include exact-limit and limit+1 boundary tests in all feature PRs. |
