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
| REQ-05 | DT-1 transitions, classified work, reasons and 15–2,000 character notes | C4 | Proposal §6, EC-13, EC-20, EC-24, EC-25, CH-009 | UML-1, 2, 3, 5 | #8 | `Ticket`, `TicketService`, `TicketController`, `ClosingJob` | `TicketStartTest`, `TicketStartIntegrationTest`, `TicketLifecycleTest`, `TicketLifecycleIntegrationTest` ([TDD-011 to 014](tdd-evidence.md)) | In Progress |
| REQ-06 | Owner reopens within 3 business days, at most 2 times | C4 | Proposal §6, EC-11, EC-12, EC-26, CH-001, CH-010 | UML-1, 2, 4, 5 | #9 | | | Planned |
| REQ-07 | Dashboard for Technician and Supervisor | C5 | Proposal §6, EC-16, EC-17, EC-21, EC-23, CH-008 | UML-1 | #10 | `DashboardSummary`, `DashboardService`, `DashboardController`, `index.html` | `DashboardSummaryTest`, `DashboardIntegrationTest`, `DashboardPageTest`, `DashboardPageScriptTest` ([TDD-017 to 020](tdd-evidence.md)) | Implemented |
| REQ-08 | First response deadline; first assignment is the response | C5 | EC-08 | UML-2 | No issue yet | | | Planned |
| REQ-09 | Critical counts 24/7, other priorities in working hours | C5 | EC-09, CH-003 | UML-2, 4 | #6 | `WorkingHoursCalendar`, `SlaPolicy` | `WorkingHoursCalendarTest`, `SlaPolicyTest` ([TDD-007/008](tdd-evidence.md)) | Implemented |
| REQ-10 | Resolution time stops while `ON_HOLD` | C5 | EC-10, EC-23, CH-008, CH-011 | UML-2, 5 | #8 and #6 | `Ticket.creditSegment`, `SlaPolicy` | `TicketLifecycleTest`, `TicketLifecycleIntegrationTest` (TDD-013), `HoldPriorityRegressionTest` (TDD-015/016) | In Progress |
| REQ-11 | Automatic closing after the reopening window | C4 | EC-14, EC-26, CH-010 | UML-1, 5 | #8 | `ClosingJob`, `Ticket.closeIfExpired`, `WorkingHoursCalendar.reopeningCutoff` | `WorkingHoursCalendarTest`, `TicketLifecycleTest`, `TicketLifecycleIntegrationTest` (TDD-014) | In Progress |
| REQ-12 | At risk when 30 minutes or less are left | C5 | EC-15, EC-23, CH-008 | UML-2 | #6, #8, #10 | `SlaPolicy`, `SlaState` | `SlaPolicyTest`, `TicketLifecycleIntegrationTest` ([TDD-008/013](tdd-evidence.md)) | Implemented |
| REQ-13 | Read one ticket and the ticket list | C1 | Proposal §4 | UML-1 | #3 | `TicketService`, `TicketController`, `GlobalExceptionHandler` | `TicketControllerIntegrationTest` | Implemented |
| REQ-14 | History entry for every status change | C4 | Proposal §4, EC-24, CH-009 | UML-1, 2, 3, 4 | #8, #9 | `StatusChange`, `Ticket`, `TicketService.history` | `TicketLifecycleIntegrationTest` (TDD-012 to 014) | In Progress |
| REQ-15 | Second of two simultaneous changes is rejected | C3 | Q1, EC-04 | UML-2, 3 | #5 assignment, #8 lifecycle, other changes pending | `Ticket`, `TicketService`, `TicketController`, `GlobalExceptionHandler`, `TicketConflictException` | `TicketAssignmentTest`, `ParallelAssignmentIntegrationTest`, `TicketStartIntegrationTest` ([TDD-005/011](tdd-evidence.md)) | In Progress |

REQ-13 is not `Verified` yet, because no test covers an empty ticket list.

## Coverage check

| Capability | Requirements | All verified? |
|---|---|---|
| C1 Ticket creation | REQ-01, REQ-13 | Yes |
| C2 Classification | REQ-04 | Yes, CH-004 was reviewed in PR #20 |
| C3 Assignment | REQ-02, REQ-15 | No, REQ-15 does not cover all changes yet |
| C4 Status transitions | REQ-05, REQ-06, REQ-11, REQ-14 | No |
| C5 SLA tracking & dashboard | REQ-03, REQ-07, REQ-08, REQ-09, REQ-10, REQ-12 | No, the client must confirm two rules of REQ-07 (TD-9), and REQ-08 (first response) remains |

The non-functional requirements are checked with the methods in SRS section 4. Results so far:

- **NFR-04:** `TransitionPermissionIntegrationTest` tried all 252 combinations of 6 actions, 7 statuses and 6 kinds of callers. All 231 combinations that are not allowed were rejected and did not change the ticket. Reopening (T8) is added with #9.
- **NFR-05:** line coverage is 299/303 in `domain` and 93/95 in `service`, together 98%.
- NFR-01, NFR-02 and NFR-03 are not measured yet (#25).

The acceptance scenarios SC-1, SC-3 and SC-4 run in `TicketScenariosAcceptanceTest`. SC-1 does not check the first response deadline, because REQ-08 is not implemented. SC-2 is added with #9.
