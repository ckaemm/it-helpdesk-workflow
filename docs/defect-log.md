# Defect Log

**Severity:** `Critical` (blocks core workflow / data loss) · `Major` (rule violated, workaround exists) · `Minor` (cosmetic / low impact)
**Status:** `Open` · `In Progress` · `Fixed` · `Verified` · `Won't Fix`

| ID | Date found | Found by | Phase / How found | Requirement | Description | Steps to reproduce | Severity | Issue / PR | Regression test | Status | Date closed |
|---|---|---|---|---|---|---|---|---|---|---|---|
| DEF-001 | 2026-12-16 | Okay Sezer | Review (PR #7 boundary check) | REQ-01 | [Boundary/Validation] Submitting a title over 200 chars (or description > 2000, requesterId > 100) bypassed domain validation and triggered a database persistence error (HTTP 500) instead of HTTP 400. | `POST /api/tickets` with a 201-character title | Major | #3 / #7 | `TicketCreationTest#rejectsTitleExceedingMaxLength`, `TicketControllerIntegrationTest#rejectsTitleExceedingMaxLengthWithBadRequest` | Verified | 2026-12-16 |

## Root-cause notes

| Defect ID | Root cause | Preventive action |
|---|---|---|
| DEF-001 | JPA `@Column(length = ...)` constraints were declared on `Ticket` without matching max-length checks in `Ticket.create(...)`, allowing oversized values to reach the database layer. | Define explicit domain max-length constants mirroring every `@Column(length = ...)` constraint and include exact-limit and limit+1 boundary tests in all feature PRs. |
