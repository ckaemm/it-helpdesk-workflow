# Traceability Matrix

Links each requirement to its source, design artefacts, implementation, and verifying tests.

Requirements are defined in [srs.md](srs.md), diagrams in [uml-models.md](uml-models.md), EC and Q sources in [elicitation.md](elicitation.md) and CH entries in [change-log.md](change-log.md).

**Status:** `Planned` · `In Progress` · `Implemented` · `Verified`

| Req ID | Requirement (short) | Capability | Source | Design / UML | Issue(s) | Implementation | Test(s) | Status |
|---|---|---|---|---|---|---|---|---|
| REQ-01 | Requester creates ticket; status `NEW` | C1 | Proposal §10, EC-01 | UML-1, 2, 3, 5 | #3 | `Ticket`, `TicketService`, `TicketController`, `GlobalExceptionHandler` | `TicketCreationTest`, `TicketControllerIntegrationTest` | Verified |
| REQ-02 | Technician assigns only to themselves, Supervisor to anyone; single assignee | C3 | Proposal §10, EC-02, EC-03, EC-04, CH-002 | UML-1, 2, 3, 5 | #5 | `Ticket`, `TicketService`, `TicketController`, `GlobalExceptionHandler`, `TicketConflictException` | `TicketAssignmentTest`, `TicketAssignmentIntegrationTest` ([TDD-004/005/006](tdd-evidence.md), [DEF-004](defect-log.md)) | Implemented |
| REQ-03 | Resolution deadline from priority; breach detection | C5 | Proposal §10, EC-07, EC-19, EC-22, CH-003, CH-007, CH-011 | UML-2 | #6, #8 | `SlaPolicy`, `Ticket`, `TicketService`, `TicketResponse` | `HoldPriorityRegressionTest` (TDD-015), `SlaPolicyTest`, `TicketSlaIntegrationTest` ([TDD-008/009](tdd-evidence.md), [DEF-005](defect-log.md)) | Implemented |
| REQ-04 | Technician/Supervisor may classify non-closed tickets. Missing role or Requester → 403. Invalid enum names → 400. Closed ticket → 409 (CH-004 on #8 branch, 400 on baseline 09508eb) | C2 | Proposal §6, EC-05, EC-06, #4, PR #11 review | UML-1, 2, 3 | #4, #8 | `Ticket`, `UserRole`, `TicketService`, `TicketController`, `GlobalExceptionHandler` | `TicketClassificationTest`, `TicketControllerIntegrationTest` ([TDD-002/003/010](tdd-evidence.md), [DEF-002](defect-log.md)) | Implemented |
| REQ-05 | DT-1 transitions, classified work, reasons and 15–2,000 character notes | C4 | Proposal §6, EC-13, EC-20, EC-24, EC-25, CH-009 | UML-1, 2, 3, 5 | #8 | `Ticket`, `TicketService`, `TicketController`, `ClosingJob` | `TicketStartTest`, `TicketStartIntegrationTest`, `TicketLifecycleTest`, `TicketLifecycleIntegrationTest` ([TDD-011 to 014](tdd-evidence.md)) | Implemented |
| REQ-06 | Owner reopens within 3 business days, at most 2 times | C4 | Proposal §6, EC-11, EC-12, EC-26, CH-001, CH-010 | UML-1, 2, 4, 5 | #9 | `Ticket.reopen`, `SlaPolicy`, `WorkingHoursCalendar.reopeningCutoff`, `TicketService`, `TicketController` | `TicketReopeningTest`, `TicketReopeningIntegrationTest`, `TicketScenariosAcceptanceTest` ([TDD-021 to 025](tdd-evidence.md)) | Implemented |
| REQ-07 | Dashboard for Technician and Supervisor | C5 | Proposal §6, EC-16, EC-17, EC-21, EC-23, CH-008 | UML-1 | #10 | `DashboardSummary`, `DashboardService`, `DashboardController`, `index.html` | `DashboardSummaryTest`, `DashboardIntegrationTest`, `DashboardPageTest`, `DashboardPageScriptTest` ([TDD-017 to 020](tdd-evidence.md)) | Implemented |
| REQ-08 | First response deadline; first assignment is the response | C5 | EC-08 | UML-2 | #30 | `Ticket`, `SlaPolicy.firstResponseDeadline`, `TicketService`, `TicketResponse` | `FirstResponseTest`, `FirstResponseIntegrationTest`, `TicketScenariosAcceptanceTest` ([TDD-026 to 029](tdd-evidence.md), [DEF-010](defect-log.md)) | Implemented |
| REQ-09 | Critical counts 24/7, other priorities in working hours | C5 | EC-09, CH-003 | UML-2, 4 | #6 | `WorkingHoursCalendar`, `SlaPolicy` | `WorkingHoursCalendarTest`, `SlaPolicyTest` ([TDD-007/008](tdd-evidence.md)) | Implemented |
| REQ-10 | Resolution time stops while `ON_HOLD` | C5 | EC-10, EC-23, CH-008, CH-011 | UML-2, 5 | #8 and #6 | `Ticket.creditSegment`, `SlaPolicy` | `TicketLifecycleTest`, `TicketLifecycleIntegrationTest` (TDD-013), `HoldPriorityRegressionTest` (TDD-015/016), `TicketReopeningIntegrationTest` (TDD-025) | Implemented |
| REQ-11 | Automatic closing after the reopening window | C4 | EC-14, EC-26, CH-010 | UML-1, 5 | #8 | `ClosingJob`, `Ticket.closeIfExpired`, `WorkingHoursCalendar.reopeningCutoff` | `WorkingHoursCalendarTest`, `TicketLifecycleTest`, `TicketLifecycleIntegrationTest` (TDD-014) | Implemented |
| REQ-12 | At risk when 30 minutes or less are left | C5 | EC-15, EC-23, CH-008 | UML-2 | #6, #8, #10 | `SlaPolicy`, `SlaState` | `SlaPolicyTest`, `TicketLifecycleIntegrationTest` ([TDD-008/013](tdd-evidence.md)) | Implemented |
| REQ-13 | Read one ticket and the ticket list | C1 | Proposal §4 | UML-1 | #3 | `TicketService`, `TicketController`, `GlobalExceptionHandler` | `TicketControllerIntegrationTest` | Verified |
| REQ-14 | History entry for every status change | C4 | Proposal §4, EC-24, CH-009 | UML-1, 2, 3, 4 | #8, #9 | `StatusChange`, `Ticket`, `TicketService.history` | `TicketLifecycleIntegrationTest` (TDD-012 to 014) | Implemented |
| REQ-15 | Second of two simultaneous changes is rejected | C3 | Q1, EC-04 | UML-2, 3 | #5 assignment, #8 lifecycle, #9 reopening, #35 classification | `Ticket`, `TicketService`, `TicketController`, `GlobalExceptionHandler`, `TicketConflictException` | `TicketAssignmentTest`, `ParallelAssignmentIntegrationTest`, `TicketStartIntegrationTest`, `TicketControllerIntegrationTest` ([TDD-005/011/030/031](tdd-evidence.md)) | Implemented |
| REQ-16 | Overdue `HIGH` or `CRITICAL` ticket is escalated once | C5 | EC-27, Q8, F30 to F35, CH-014 | UML-1, 2 | #45 | `Ticket.escalateIfOverdue`, `EscalationJob`, `TicketRepository`, `TicketResponse`, `DashboardSummary`, `index.html` | `TicketEscalationTest`, `EscalationIntegrationTest`, `DashboardPageScriptTest` ([TDD-032 to 036](tdd-evidence.md)) | Implemented |

REQ-13 is `Verified`. `TicketControllerIntegrationTest#returnsEmptyListWhenThereAreNoTickets` (`4daf519`, #25) covers the empty ticket list.

## Coverage check

| Capability | Requirements | Tested and reviewed? |
|---|---|---|
| C1 Ticket creation | REQ-01, REQ-13 | Yes |
| C2 Classification | REQ-04 | Yes, CH-004 was reviewed in PR #20 |
| C3 Assignment | REQ-02, REQ-15 | Yes, reviewed in PR #18, PR #20, PR #31 and PR #40 |
| C4 Status transitions | REQ-05, REQ-06, REQ-11, REQ-14 | Yes, reviewed in PR #20 and PR #31 |
| C5 SLA tracking & dashboard | REQ-03, REQ-07, REQ-08, REQ-09, REQ-10, REQ-12, REQ-16 | Yes, but REQ-16 only after the code was written (26 December 2026, #45). The client confirmed REQ-16. The others were reviewed in PR #19, PR #20, PR #23 and PR #34, and the client confirmed TD-9 and TD-10 |

The non-functional requirements are checked with the methods in SRS section 4. Results so far:

- **NFR-04:** `TransitionPermissionIntegrationTest` tried all 294 combinations of 7 actions, 7 statuses and 6 kinds of callers. All 272 combinations that are not allowed were rejected and did not change the ticket. Reopening (T8) was added with #9.
- **NFR-05:** the earlier recorded measurement was 331/334 in `domain` and 106/108 in `service` (437/442, 98.9%). The later PostgreSQL candidate run on 26 December 2026 at `56e863f496507864b1403936a2b8e6978e42a6cb` recorded 338/341 and 122/126 respectively (460/467, 98.50%); see [release validation](release-42-validation.md#v020-candidate-verification--26-december-2026). Both exceed 80% in the domain/service scope. These are different historical measurements; the candidate coverage is not represented as a new measurement at the tagged release commit. The exact tag separately passed 263 tests on each database.
- **NFR-01 and NFR-02:** both targets were met on 2026-12-22, see [the results](#load-check-of-22-december-2026).
- **NFR-03:** the target was met on 2026-12-22. Cemil Koca created 1,000 tickets, killed the application container with SIGKILL and started it again. `/health` was `UP` after 2.19 seconds (limit 60 seconds), and all 1,000 tickets were unchanged. The check used Docker 29.6.2 and PostgreSQL 16.16 on an Apple M5 computer with 16 GB memory, and an image built from PR #29 (`47cdb44`). The commands are in [the comment on PR #29](https://github.com/ckaemm/it-helpdesk-workflow/pull/29#issuecomment-7962129141).
- **NFR-06:** independent setup reported by Anıl Güler at `f7cc82884f721036de173ec0356eb88f47cc9734` on 25 December 2026: 6 min 17 sec against a 15-minute target. AI was used only to prepare the report after the manual setup. Corrected timestamps, conditions, README improvements and limitations are in [EV-009](evidence-index.md#independent-setup-for-nfr-06-38). Reported target met. The terminal output was not kept. The result is based on the time that the participant reported; raw execution evidence is unavailable. See #38 and the documentation review in PR #44. The earlier [EV-006](evidence-index.md#independent-windows-setup) remains an untimed setup attempt.

The acceptance scenarios SC-1 to SC-4 run in `TicketScenariosAcceptanceTest`.

### Load check of 22 December 2026

The program `tools/LoadCheck.java` ran against the packaged application of revision `7f03b26` with an empty database.

| Requirement | Requests | Failed | Median | 95% finished in | Slowest | Target for 95% |
|---|---:|---:|---:|---:|---:|---|
| NFR-02 dashboard summary | 100 | 0 | 39.5 ms | 54.5 ms | 67.5 ms | 1 second, met |
| NFR-01 create and read | 5,937 | 0 | 1.8 ms | 9.1 ms | 29.7 ms | 500 ms, met |
| NFR-01 only create | 2,977 | 0 | 2.5 ms | 9.7 ms | 29.7 ms | |
| NFR-01 only read one ticket | 2,960 | 0 | 1.5 ms | 2.2 ms | 4.2 ms | |

**Workload.** First 10,000 synthetic tickets were created over the API: 1,000 new, 2,000 assigned, 3,000 in progress, 1,000 on hold and 3,000 resolved. Then the dashboard was requested 100 times, one after another. After that 20 users worked at the same time for 5 minutes. Each user created a ticket and read a random stored ticket in turn, with a pause of 1 second after each request. At the end there were 12,977 tickets.

**Environment.** One laptop with Windows 11, Intel i7-12700H and 32 GB memory, Java 21 and PostgreSQL 17.6. The application, the database and the program ran on the same laptop.

**Limits.** There was no network between the user and the server, so real users will wait longer. The project uses PostgreSQL 16 in Docker, but this check used version 17 without Docker. The SRS does not say how long users pause, so the pause of 1 second is our choice.

To repeat it, start the application with an empty test database and run:

```bash
java tools/LoadCheck.java http://localhost:8080 10000 300
```
