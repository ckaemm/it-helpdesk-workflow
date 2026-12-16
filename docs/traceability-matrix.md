# Traceability Matrix

Links each requirement to its source, design artefacts, implementation, and verifying tests.

**Status:** `Planned` · `In Progress` · `Implemented` · `Verified`

| Req ID | Requirement (short) | Capability | Source | Design / UML | Issue(s) | Implementation | Test(s) | Status |
|---|---|---|---|---|---|---|---|---|
| REQ-01 | Requester creates ticket; status `NEW` | C1 | Proposal §10 | Pending SRS/UML (#2) | #3 | `Ticket`, `TicketService`, `TicketController`, `GlobalExceptionHandler` | `TicketCreationTest`, `TicketControllerIntegrationTest` | Verified |
| REQ-02 | Only Technician/Supervisor may assign; single assignee | C3 | Proposal §10 | Pending SRS/UML (#2) | #5 | | | Planned |
| REQ-03 | Resolution deadline from priority; breach detection | C5 | Proposal §10 | Pending SRS/UML (#2) | #6 | | | Planned |
| REQ-04 | Technician/Supervisor may classify non-closed tickets. Missing role or Requester → 403. Invalid enum names → 400. | C2 | Proposal §6, #4, PR #11 review | Pending SRS/UML (#2) | #4 | `Ticket`, `UserRole`, `TicketService`, `TicketController`, `GlobalExceptionHandler` | `TicketClassificationTest`, `TicketControllerIntegrationTest` ([TDD-002/003](tdd-evidence.md), [DEF-002](defect-log.md)) | Implemented |

## Coverage check

| Capability | Requirements | All verified? |
|---|---|---|
| C1 Ticket creation | REQ-01 | Yes (PR #7) |
| C2 Classification | REQ-04 | In Review (PR #11) |
| C3 Assignment | REQ-02 | No |
| C4 Status transitions | | No |
| C5 SLA tracking & dashboard | REQ-03 | No |
