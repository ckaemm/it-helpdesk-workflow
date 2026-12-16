# TDD Evidence

Evidence that business rules were developed test-first (red → green → refactor). Each row links to the commits that show each step.

## Summary

| ID | Requirement | Rule under test | Test (class#method) | Red commit | Green commit | Refactor commit | Author(s) | Reviewer | PR |
|---|---|---|---|---|---|---|---|---|---|
| TDD-001 | REQ-01 | Ticket creation invariants (`NEW` status, non-blank fields, controlled `Clock` timestamp) | `TicketCreationTest#createsTicketWithNewStatusAndFixedClockTimestamp` & validation tests | `90f0363` (`tdd-red-01`) | `b40af5c` | `6d714db` | Cemil Koca | Okay Sezer (pending) | #7 |

## Cycle details

### TDD-001 — Ticket creation invariants and controlled timestamp

- **Requirement:** REQ-01
- **Acceptance criterion:** Given a valid `title`, `description`, and `requesterId`, a new `Ticket` is persisted with status `NEW`, trimmed fields, and `createdAt`/`updatedAt` set from the injected `Clock`; null or blank fields throw `InvalidTicketException` and are never persisted.
- **Red (`90f0363`, tag `tdd-red-01`):**
  - Command: `mvn -B test -Dtest=TicketCreationTest`
  - Observed failure output:
    ```text
    [ERROR] Tests run: 13, Failures: 13, Errors: 0, Skipped: 0
    [ERROR] TicketCreationTest.createsTicketWithNewStatusAndFixedClockTimestamp:58
    expected: "Projector failure in Lab B-104"
     but was: null
    [ERROR] TicketCreationTest.rejectsNullOrBlankTitle:72 Expecting code to raise a throwable.
    [ERROR] TicketCreationTest.rejectsNullOrBlankDescription:83 Expecting code to raise a throwable.
    [ERROR] TicketCreationTest.rejectsNullOrBlankRequesterId:94 Expecting code to raise a throwable.
    ```
  - **Why Red proved missing behavior:** All classes and tests compiled cleanly; `TicketService.createTicket` returned an unimplemented stub (`new Ticket()`), so all 13 behavioral assertions failed solely on missing validation, status initialization, and timestamp assignment rather than compilation or environment errors.
- **Green (`b40af5c`):**
  - Implemented validation, `Clock.instant()` timestamps, `TicketStatus.NEW` initialization, persistence in `TicketService`, REST endpoints in `TicketController`, exception mapping in `GlobalExceptionHandler`, and HTTP integration checks in `TicketControllerIntegrationTest`.
  - Command: `mvn -B clean verify` → `Tests run: 17, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`).
- **Refactor (`6d714db`):**
  - Moved creation invariant enforcement and field trimming out of `TicketService` into a static `Ticket.create(title, description, requesterId, now)` domain factory with a shared `requireNonBlank(...)` helper, and made the default JPA constructor `protected`.
  - Re-ran `mvn -B clean verify` → `Tests run: 17, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`; JaCoCo line coverage: `service` 100%, `controller` 100%, `domain` ~91.1%).
- **Notes:** Representative Red revision is permanently retained via Git tag `tdd-red-01`.
