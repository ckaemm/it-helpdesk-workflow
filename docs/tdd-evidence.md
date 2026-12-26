# TDD Evidence

Evidence that business rules were developed test-first (red → green → refactor). Each row links to the commits that show each step.

## Summary

| ID | Requirement | Rule under test | Test (class#method) | Red commit | Green commit | Refactor commit | Author(s) | Reviewer | PR |
|---|---|---|---|---|---|---|---|---|---|
| TDD-001 | REQ-01 | Ticket creation invariants (`NEW` status, non-blank fields, controlled `Clock` timestamp) | `TicketCreationTest#createsTicketWithNewStatusAndFixedClockTimestamp` & validation tests | `90f0363` (`tdd-red-01`) | `b40af5c` | `6d714db` | Cemil Koca | Okay Sezer | #7 |
| TDD-002 | REQ-04 | Ticket classification (category, priority, role checks, timestamp update) | `TicketClassificationTest#technicianClassifiesTicketAndUpdatesTimestamp` & auth/validation tests | `d72caa1` (`tdd-red-02`) | `ff474d0` | `02286a9` (see deviation below) | Cemil Koca | Okay Sezer (changes requested, then approved, EV-005) | #11 |
| TDD-003 | REQ-04 / DEF-002 | Missing role header returns 403 | `TicketControllerIntegrationTest#rejectsClassificationWithoutRoleWithForbidden` | `807f482` (`tdd-red-03`) | `d1ef9bd` | `2db52b1` | Cemil Koca | Okay Sezer (approved, EV-005) | #11 |
| TDD-004 | REQ-02 | Ticket assignment (roles, single assignee, version and status rules) | `TicketAssignmentTest` | `15d89be` (`tdd-red-04`) | `3ee5333` | `6969eb0` | Okay Sezer | Cemil Koca (changes requested, then approved, [review](https://github.com/ckaemm/it-helpdesk-workflow/pull/18#pullrequestreview-6394202579)) | #18 |
| TDD-005 | REQ-02, REQ-15 | Assign endpoint, error codes and parallel assignment | `TicketAssignmentIntegrationTest`, `ParallelAssignmentIntegrationTest` | `1c0ad16` (`tdd-red-05`) | `9423d15` | `63af855` | Okay Sezer | Cemil Koca (changes requested, then approved, [review](https://github.com/ckaemm/it-helpdesk-workflow/pull/18#pullrequestreview-6394202579)) | #18 |
| TDD-006 | REQ-02, REQ-15 / DEF-004 | A fractional version is rejected and the ticket does not change | `TicketAssignmentIntegrationTest#rejectsFractionalVersionWithoutChangingTicket` | `60f7ae1` (`tdd-red-06`) | `1ae433e` | Not needed | Okay Sezer | Cemil Koca (approved, [review](https://github.com/ckaemm/it-helpdesk-workflow/pull/18#pullrequestreview-6394202579)) | #18 |
| TDD-007 | REQ-09 | Working hours calendar | `WorkingHoursCalendarTest` | `9a50855` (`tdd-red-07`) | `6c5f0dd` | `d89a0d3` | Okay Sezer | Cemil Koca (changes requested, then approved, [review](https://github.com/ckaemm/it-helpdesk-workflow/pull/19#pullrequestreview-6397706588)) | #19 |
| TDD-008 | REQ-03, REQ-09, REQ-12 | Resolution deadline, priority change, breach and at risk state | `SlaPolicyTest`, `TicketSlaIntegrationTest` | `b803ee8` (`tdd-red-08`) | `6d751b2` | `183207b` | Okay Sezer | Cemil Koca (changes requested, then approved, [review](https://github.com/ckaemm/it-helpdesk-workflow/pull/19#pullrequestreview-6397706588)) | #19 |
| TDD-009 | REQ-03 / DEF-005 | Lowering the priority never moves the deadline earlier | `SlaPolicyTest#loweredPriorityNeverMovesTheDeadlineEarlier`, `TicketSlaIntegrationTest#keepsSavedDeadlineWhenRaisedPriorityIsLoweredAgain` | `b4670a2` (`tdd-red-09`) | `f7aba36` | Not needed | Okay Sezer | Cemil Koca (approved, [review](https://github.com/ckaemm/it-helpdesk-workflow/pull/19#pullrequestreview-6397706588)) | #19 |
| TDD-010 | REQ-04 / CH-004 | CLOSED classification returns 409 without changes | TicketClassificationTest, TicketControllerIntegrationTest | `2b500dc` (`tdd-red-10`) | `209162e` | Existing handler reused | Cemil Koca | Okay Sezer (changes requested, then approved, [review](https://github.com/ckaemm/it-helpdesk-workflow/pull/20#pullrequestreview-6443663052)) | Issue #8 |
| TDD-011 | REQ-05 / REQ-15 | Start classified work (DT-1 T2) | TicketStartTest, TicketStartIntegrationTest | `4a98e46` (`tdd-red-11`) | `aa39168` | `9019560` | Cemil Koca | Okay Sezer (changes requested, then approved, [review](https://github.com/ckaemm/it-helpdesk-workflow/pull/20#pullrequestreview-6443663052)) | Issue #8 |
| TDD-012 | REQ-05, REQ-14 | Resolve, close and record status changes | TicketLifecycleIntegrationTest | `f8150e0` (`tdd-red-12`) | `08a2596` | `6ecb70b` | Cemil Koca | Okay Sezer (changes requested, then approved, [review](https://github.com/ckaemm/it-helpdesk-workflow/pull/20#pullrequestreview-6443663052)) | Issue #8 |
| TDD-013 | REQ-10, REQ-12 | Hold and resume across priority changes | TicketLifecycleTest, TicketLifecycleIntegrationTest | `bee5501` (`tdd-red-13`) | `6243cb3` | See notes | Cemil Koca | Okay Sezer (changes requested, then approved, [review](https://github.com/ckaemm/it-helpdesk-workflow/pull/20#pullrequestreview-6443663052)) | Issue #8 |
| TDD-014 | REQ-11, REQ-14 | Close strictly after the third weekday | WorkingHoursCalendarTest, TicketLifecycleTest, TicketLifecycleIntegrationTest | `0ac0560` (`tdd-red-14`) | `caf7538` | See notes | Cemil Koca | Okay Sezer (changes requested, then approved, [review](https://github.com/ckaemm/it-helpdesk-workflow/pull/20#pullrequestreview-6443663052)) | Issue #8 |
| TDD-015 | REQ-03, REQ-10 / DEF-006 | Weekend hold and downgrade | HoldPriorityRegressionTest#loweringToHighDoesNotConvertWeekendHoursIntoWorkingHours | `67a8de3` (`tdd-red-15`) | `6f87fac` | No further refactor | Cemil Koca | Okay Sezer (approved, [review](https://github.com/ckaemm/it-helpdesk-workflow/pull/20#pullrequestreview-6443663052)) | #20 |
| TDD-016 | REQ-03, REQ-10 / DEF-007 | Resume without a breach | HoldPriorityRegressionTest#resumingAfterAnOvernightHoldDoesNotCauseABreach | `745eeed` (`tdd-red-16`) | `039bd81` | No further refactor | Cemil Koca | Okay Sezer (approved, [review](https://github.com/ckaemm/it-helpdesk-workflow/pull/20#pullrequestreview-6443663052)) | #20 |
| TDD-017 | REQ-07 | Dashboard numbers and order of urgent tickets | `DashboardSummaryTest` | `5d1baa3` (`tdd-red-17`) | `d1eec7b` | Not needed | Okay Sezer | Cemil Koca (changes requested, then approved, [review](https://github.com/ckaemm/it-helpdesk-workflow/pull/23#pullrequestreview-6446743921)) | #23 |
| TDD-018 | REQ-07 | Summary endpoint, roles and old tickets without a deadline | `DashboardIntegrationTest`, `DashboardSummaryTest#acceptsOldTicketsThatHaveAPriorityButNoDeadline` | `55bac69` (`tdd-red-18`) | `85465ae` | Not needed | Okay Sezer | Cemil Koca (changes requested, then approved, [review](https://github.com/ckaemm/it-helpdesk-workflow/pull/23#pullrequestreview-6446743921)) | #23 |
| TDD-019 | REQ-07 | Dashboard page at the root address | `DashboardPageTest` | `44cef0c` (`tdd-red-19`) | `5c4a1c4` | Not needed | Okay Sezer | Cemil Koca (changes requested, then approved, [review](https://github.com/ckaemm/it-helpdesk-workflow/pull/23#pullrequestreview-6446743921)) | #23 |
| TDD-020 | REQ-07 / DEF-008 | Only the newest dashboard request changes the page | `DashboardPageScriptTest` | `52ea521` (`tdd-red-20`) | `f296270` | Not needed | Okay Sezer | Cemil Koca (approved, [review](https://github.com/ckaemm/it-helpdesk-workflow/pull/23#pullrequestreview-6446743921)) | #23 |
| TDD-021 | REQ-06 | Reopening window of 3 business days, only for `RESOLVED` | `TicketReopeningTest` | `aa000d9` (`tdd-red-21`) | `f020d06` | Not needed | Okay Sezer | Cemil Koca (approved, [review](https://github.com/ckaemm/it-helpdesk-workflow/pull/31#pullrequestreview-6474899829)) | Issue #9 |
| TDD-022 | REQ-06 | The third reopening is rejected | `TicketReopeningTest#thirdReopeningIsRejectedInsideTheWindow` | `47fd038` (`tdd-red-22`) | `48877f2` | Not needed | Okay Sezer | Cemil Koca (approved, [review](https://github.com/ckaemm/it-helpdesk-workflow/pull/31#pullrequestreview-6474899829)) | Issue #9 |
| TDD-023 | REQ-06, REQ-03 | The resolution time starts again after a reopening | `TicketReopeningTest#resolutionTimeStartsAgainWithTheSamePriority`, `#loweredPriorityCountsFromTheReopening` | `8f7274d` (`tdd-red-23`) | `db73fab` | Not needed | Okay Sezer | Cemil Koca (approved, [review](https://github.com/ckaemm/it-helpdesk-workflow/pull/31#pullrequestreview-6474899829)) | Issue #9 |
| TDD-024 | REQ-06, REQ-15 | Reopen endpoint, only for the owner | `TicketReopeningIntegrationTest` | `2346908` (`tdd-red-24`) | `7f93ec7` | See notes | Okay Sezer | Cemil Koca (approved, [review](https://github.com/ckaemm/it-helpdesk-workflow/pull/31#pullrequestreview-6474899829)) | Issue #9 |
| TDD-025 | REQ-10 / DEF-009 | The paused time starts from zero after a reopening | `TicketReopeningIntegrationTest#pausedTimeStartsAgainFromZero` | `1a82d8d` (`tdd-red-25`) | `084bdc1` | Not needed | Okay Sezer | Cemil Koca (approved, [review](https://github.com/ckaemm/it-helpdesk-workflow/pull/31#pullrequestreview-6474899829)) | #31 |
| TDD-026 | REQ-08 | First response deadline from the creation time | `FirstResponseTest` | `b19025c` (`tdd-red-26`) | `848ab54` | Not needed | Okay Sezer | Cemil Koca (changes requested, then approved, [review](https://github.com/ckaemm/it-helpdesk-workflow/pull/34#pullrequestreview-6496900124)) | Issue #30 |
| TDD-027 | REQ-08 | The first assignment is the response, and its result stays fixed | `FirstResponseTest` | `163ce81` (`tdd-red-27`) | `344e8d0` | Not needed | Okay Sezer | Cemil Koca (changes requested, then approved, [review](https://github.com/ckaemm/it-helpdesk-workflow/pull/34#pullrequestreview-6496900124)) | Issue #30 |
| TDD-028 | REQ-08 | First response in the ticket response of the API | `FirstResponseIntegrationTest`, `TicketScenariosAcceptanceTest#normalFlow` | `f377275` (`tdd-red-28`) | `516e25a` | Not needed | Okay Sezer | Cemil Koca (changes requested, then approved, [review](https://github.com/ckaemm/it-helpdesk-workflow/pull/34#pullrequestreview-6496900124)) | Issue #30 |
| TDD-029 | REQ-08 / DEF-010 | A ticket classified before the upgrade gets its deadline | `FirstResponseIntegrationTest#ticketClassifiedBeforeTheUpgradeGetsItsDeadline`, `#ticketListShowsTheDeadlineOfATicketClassifiedBeforeTheUpgrade` | `5b7a26e` (`tdd-red-29`) | `7e04a99` | Not needed | Okay Sezer | Cemil Koca (approved, [review](https://github.com/ckaemm/it-helpdesk-workflow/pull/34#pullrequestreview-6496900124)) | #34 |
| TDD-030 | REQ-15 | A classification with an old version is rejected and changes nothing | `TicketControllerIntegrationTest#rejectsClassificationWithAnOldVersionAndKeepsTheTicket` | `65a72b0` (`tdd-red-30`) | `1c9e3a3` | Not needed | Recep Göktuğ Avcı | Okay Sezer (approved, [review](https://github.com/ckaemm/it-helpdesk-workflow/pull/40#pullrequestreview-6497703987)) | #40 |
| TDD-031 | REQ-15 | A classification without a version is rejected | `TicketControllerIntegrationTest#rejectsClassificationWithoutAVersionAndKeepsTheTicket` | `bc8cd18` (`tdd-red-31`) | `0602ab3` | Not needed | Recep Göktuğ Avcı | Okay Sezer (approved, [review](https://github.com/ckaemm/it-helpdesk-workflow/pull/40#pullrequestreview-6497703987)) | #40 |
| TDD-032 | REQ-16 | An urgent ticket is escalated once at its deadline | `TicketEscalationTest#urgentTicketIsEscalatedAtItsDeadline`, `#escalationTimeIsSavedOnlyOnce` | `c0a5286` (`tdd-red-32`) | `b934d7c` | Not needed | Okay Sezer | Cemil Koca (commented, then approved, [review](https://github.com/ckaemm/it-helpdesk-workflow/pull/46#pullrequestreview-6514608659)) | Issue #45 |
| TDD-033 | REQ-16 | `MEDIUM`, `LOW` and resolved tickets are not escalated | `TicketEscalationTest#otherPrioritiesAreNotEscalated`, `#resolvedTicketIsNotEscalated` | `3667f18` (`tdd-red-33`) | `63a40e1` | Not needed | Okay Sezer | Cemil Koca (commented, then approved, [review](https://github.com/ckaemm/it-helpdesk-workflow/pull/46#pullrequestreview-6514608659)) | Issue #45 |
| TDD-034 | REQ-16 | A reopened ticket can be escalated again | `TicketEscalationTest#reopenedTicketCanBeEscalatedAgain` | `ed68b92` (`tdd-red-34`) | `fcf872c` | Not needed | Okay Sezer | Cemil Koca (commented, then approved, [review](https://github.com/ckaemm/it-helpdesk-workflow/pull/46#pullrequestreview-6514608659)) | Issue #45 |
| TDD-035 | REQ-16 | The job saves the escalation, the API and the dashboard summary show it | `EscalationIntegrationTest` | `d4a19d1` (`tdd-red-35`) | `71a7028` | Not needed | Okay Sezer | Cemil Koca (commented, then approved, [review](https://github.com/ckaemm/it-helpdesk-workflow/pull/46#pullrequestreview-6514608659)) | Issue #45 |
| TDD-036 | REQ-16 | The dashboard page shows the escalation time | `DashboardPageScriptTest#showsTheEscalationTime` | `843348c` (`tdd-red-36`) | `5929072` | Not needed | Okay Sezer | Cemil Koca (commented, then approved, [review](https://github.com/ckaemm/it-helpdesk-workflow/pull/46#pullrequestreview-6514608659)) | Issue #45 |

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

### TDD-002 — Ticket classification and role authorization

- **Requirement:** REQ-04
- **Acceptance criterion:** A Technician or Supervisor can set category and priority on an open ticket, updating `updatedAt` from `Clock`; Requester or missing role calls fail with `UnauthorizedRoleException` (HTTP 403), and missing category or priority fails with `InvalidTicketException` (HTTP 400).
- **Red (`d72caa1`, tag `tdd-red-02`):**
  - Command: `mvn -B test -Dtest=TicketClassificationTest`
  - Observed failure output:
    ```text
    [ERROR] Tests run: 7, Failures: 6, Errors: 0, Skipped: 0
    [ERROR] TicketClassificationTest.technicianClassifiesTicketAndUpdatesTimestamp:73 expected: HARDWARE but was: null
    [ERROR] TicketClassificationTest.supervisorCanReclassifyTicket:85 expected: NETWORK but was: null
    [ERROR] TicketClassificationTest.rejectsRequesterRole:93 Expecting code to raise a throwable.
    [ERROR] TicketClassificationTest.rejectsNullCallerRole:104 Expecting code to raise a throwable.
    [ERROR] TicketClassificationTest.rejectsNullCategory:113 Expecting code to raise a throwable.
    [ERROR] TicketClassificationTest.rejectsNullPriority:123 Expecting code to raise a throwable.
    ```
  - **Why Red proved missing behavior:** `TicketService.classifyTicket` compiled and returned `getTicket(id)` unchanged, so `rejectsUnknownTicketId` passed while all 6 classification and authorization tests failed directly on missing domain behavior.
- **Green (`ff474d0`):**
  - Added role and field validation in `TicketService.classifyTicket`, `ClassifyTicketRequest`, `PATCH /api/tickets/{id}/classify` in `TicketController`, 403/400 handlers in `GlobalExceptionHandler`, and 5 integration tests in `TicketControllerIntegrationTest`.
  - Command: `mvn -B clean verify` -> `Tests run: 34, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`).
- **Refactor (`02286a9`):**
  - Moved classification validation into `Ticket.classify(...)` and role checks into `UserRole.canManageTickets()`, removing temporary raw setters from `Ticket`.
  - **Deviation:** This commit also introduced the CLOSED guard without a prior failing test. Okay Sezer flagged this in PR #11. Commit `96916e3` adds retrospective regression coverage in `TicketClassificationTest#rejectsReclassificationOfClosedTicketWithoutChanges`. The original Red revision did not cover this rule.
  - Re-ran `mvn -B clean verify` -> `Tests run: 34, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`; JaCoCo line coverage: `service` 100%, `controller` 100%, `domain` 95.9%).
- **Notes:** Red commit preserved via Git tag `tdd-red-02`.

### TDD-003 — Missing classification role header (2026-12-16)

REQ-04, issue #4, PR #11, DEF-002. Run `mvn -B -ntp clean verify` at each revision.

- **Red** (`807f482`, tag `tdd-red-03`). A valid PATCH without `X-User-Role` failed at HTTP binding before the service could reject the missing role. The original null-role unit test called the service directly.

  ```text
  com.uni.helpdesk.controller.TicketControllerIntegrationTest.rejectsClassificationWithoutRoleWithForbidden -- Time elapsed: 0.006 s <<< FAILURE!
  java.lang.AssertionError: Status expected:<403> but was:<400>
  [ERROR] Tests run: 35, Failures: 1, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```

- **Green** (`d1ef9bd`). Allow an absent header at binding time so the service rejects a null role with 403. Unknown role names still return 400.

  ```text
  [INFO] Tests run: 35, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```

- **Refactor** (`2db52b1`). Extracted the MockMvc classification request builder. Each test still controls whether it supplies a role. All 35 tests passed again.
- **Regression** (`96916e3`). Added the CLOSED test and two invalid enum cases. Strengthened reclassification and GET checks after successful and forbidden requests. All 38 tests passed locally (EV-003).

### TDD-004 — Ticket assignment rules (2026-12-17)

REQ-02, issue #5. The rules were clarified in `ef29d19` after the independent requirement review (CH-006), before any test or code was written.

- **Red** (`15d89be`). Command: `mvn -B -ntp test`. The commit has 23 tests and a scaffold that only makes them compile: an `assignTicket` method that returns the ticket unchanged, a plain `version` field and the `TicketConflictException` class. It has no assignment rule.

  ```text
  [ERROR] TicketAssignmentTest.technicianTakesNewTicket:71
  expected: "tech-a"
   but was: null
  [ERROR] TicketAssignmentTest.rejectsTechnicianTakingAssignedTicketWithCurrentVersion:112
  Expecting code to raise a throwable.
  [ERROR] Tests run: 61, Failures: 22, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```

  The 22 failures come from missing rules, not from compile errors. `rejectsUnknownTicketId` already passed, because `getTicket` had this check. The 38 older tests passed.
- **Green** (`3ee5333`). Added the checks in the order of the SRS (section 5, DT-1) and `Ticket.assignTo`. The tests were not changed. Command: `mvn -B -ntp clean verify`.

  ```text
  [INFO] Tests run: 61, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```

- **Refactor** (`6969eb0`). Moved the permission and version checks into small methods and reused the field validation of `Ticket` for the technician ID. All 61 tests passed again. JaCoCo line coverage: service 35/35, controller 29/29, domain 83/85.
- **Notes.** All assignment rules were written as one cycle, so the step is larger than usual. The REST endpoint and the database check for parallel requests are not part of this cycle.

### TDD-005 — Assign endpoint and parallel assignment (2026-12-17)

REQ-02 and REQ-15, issue #5, PR #18.

- **Red** (`1c0ad16`). Command: `mvn -B -ntp test`. The commit has only tests. There was no assign endpoint, and the database did not check the version.

  ```text
  [ERROR] ParallelAssignmentIntegrationTest.savesOnlyOneOfTwoParallelAssignments:72
  Expecting actual:
    ["tech-a", "tech-b"]
  to contain only once:
    ["rejected"]
  [ERROR] TicketAssignmentIntegrationTest.rejectsOldVersionWithConflict:90 Status expected:<409> but was:<404>
  [ERROR] Tests run: 70, Failures: 9, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```

  The first failure shows a real problem. Two technicians took the same version at the same time and both got a success answer, but only one of them was saved. The other 8 tests failed because the endpoint or the `version` field in the response was missing.
- **Green** (`9423d15`). Added `PATCH /api/tickets/{id}/assign`, `version` in the ticket response, `@Version` on the ticket and the 409 answers. The tests were not changed. Command: `mvn -B -ntp clean verify`.

  ```text
  [INFO] Tests run: 70, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```

- **Refactor** (`63af855`). The two 409 handlers now share one method and one message. All 70 tests passed again, also after merging `main`. JaCoCo line coverage: service 35/35, controller 37/37, domain 83/85.
- **Notes.** The parallel test does not depend on luck. The test clock makes both requests wait for each other after the version check and before saving. The tests of this repository run on H2. In the PR #18 review Cemil Koca also ran all 70 tests on PostgreSQL 16 and repeated each parallel test 20 times, all passed. After the review, commit `4e706c6` lets the test accept only the optimistic locking exception. With `@Version` removed for a local check, both parallel tests failed as expected.

### TDD-006 — Fractional version (2026-12-17)

REQ-02 and REQ-15, issue #5, PR #18, DEF-004. Cemil Koca found this defect in the review.

- **Red** (`60f7ae1`, tag `tdd-red-06`). Command: `mvn -B -ntp test`. The test sends the versions 0.9 and 1.5 for a ticket with version 0. They were cut to 0 and 1, so the first one was accepted and the second one was seen as an old version.

  ```text
  [ERROR] rejectsFractionalVersionWithoutChangingTicket:122 Status expected:<400> but was:<200>
  [ERROR] rejectsFractionalVersionWithoutChangingTicket:122 Status expected:<400> but was:<409>
  [ERROR] Tests run: 72, Failures: 2, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```

- **Green** (`1ae433e`). `JsonConfig` rejects decimal numbers in integer fields with 400. The test also reads the ticket again and compares the whole answer, so status, assignee, version and `updatedAt` did not change.

  ```text
  [INFO] Tests run: 72, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```

- **Refactor.** Not needed, the fix is one small configuration class.

### TDD-007 — Working hours calendar (2026-12-17)

REQ-09, issue #6. The rules were clarified in `581f8b6` after the independent requirement review (CH-007), before any test or code was written.

- **Red** (`9a50855`, tag `tdd-red-07`). Command: `mvn -B -ntp test`. The commit has 21 tests and a scaffold: `addWorkingTime` returns the start and `workingTimeBetween` returns zero.

  ```text
  [ERROR] WorkingHoursCalendarTest.addsOnlyWorkingTime:39
  expected: 2026-12-22T05:30:01Z
   but was: 2026-12-21T14:29:59Z
  [ERROR] Tests run: 93, Failures: 18, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```

  Three examples passed already, because their correct answer is zero: only the lunch break, only the weekend and no time at all.
- **Green** (`6c5f0dd`). Every working day has two intervals, and the calendar takes the time from one interval after the other. The tests were not changed. All 93 tests passed.
- **Refactor** (`d89a0d3`). Both methods now use the same list of intervals for a day. All 93 tests passed again.

### TDD-008 — Resolution deadline and SLA state (2026-12-17)

REQ-03, REQ-09 and REQ-12, issue #6.

- **Red** (`b803ee8`, tag `tdd-red-08`). Command: `mvn -B -ntp test`. The commit has 29 new tests and a scaffold: empty fields on the ticket, `SlaPolicy` without rules and its configuration. Three older test classes only got the new constructor and method parameter.

  ```text
  [ERROR] SlaPolicyTest.raisedPriorityCountsFromTheChange:52
  expected: 2026-12-21T14:30:00Z
   but was: null
  [ERROR] SlaPolicyTest.countsTheLast30MinutesInWorkingTime:110
  expected: AT_RISK
   but was: ON_TRACK
  [ERROR] Tests run: 122, Failures: 25, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```

  Four examples passed already, because the scaffold always answers `ON_TRACK`.
- **Green** (`6d751b2`). Added the deadline rules, the SLA state and the two new response fields. The tests were not changed.

  ```text
  [INFO] Tests run: 122, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```

- **Refactor** (`183207b`). Moved the target times into their own method. All 122 tests passed again. JaCoCo line coverage: service 37/37, controller 38/38, domain 163/165.

### TDD-009 — Lowered priority (2026-12-17)

REQ-03, issue #6, PR #19, DEF-005. Cemil Koca found this case in the review. The client representative confirmed the new rule before the fix (F16).

- **Red** (`b4670a2`, tag `tdd-red-09`). Command: `mvn -B -ntp test`. Two tests run the full sequence LOW, HIGH, MEDIUM with a controlled clock, one on the domain classes and one through HTTP and the database. They check the deadline and the SLA state.

  ```text
  [ERROR] SlaPolicyTest.loweredPriorityNeverMovesTheDeadlineEarlier:82
  expected: 2026-12-24T07:00:00Z
   but was: 2026-12-22T14:30:00Z
  [ERROR] Tests run: 124, Failures: 2, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```

- **Green** (`f7aba36`). When the priority is lowered, the later one of the current and the new deadline is used.

  ```text
  [INFO] Tests run: 124, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```

- **Refactor.** Not needed, the fix is two lines in one method.

### TDD-010 — Closed ticket classification (2026-12-18)

Issue #8, REQ-04, CH-004. PR #11 treated classification of a closed ticket as invalid input (400). The approved change treats this as a state conflict (409). In `TicketClassificationTest.rejectsReclassificationOfClosedTicketWithoutChanges`, the old expectation of InvalidTicketException was replaced with TicketConflictException. The assertions that no fields change and no save occurs remain in place.

Red at `2b500dc`, using `mvn -B -ntp test`. A new MockMvc test seeded a CLOSED row and exercised the existing endpoint. Both the exception and HTTP mapping were wrong for the revised criterion.

```text
[ERROR]   TicketControllerIntegrationTest.rejectsClosedTicketClassificationWithConflict:209 Status expected:<409> but was:<400>
  com.uni.helpdesk.domain.InvalidTicketException: Closed tickets cannot be reclassified.
[ERROR] Tests run: 125, Failures: 2, Errors: 0, Skipped: 0
```

Green at `209162e`, using `mvn -B -ntp clean verify`. Only the exception type changed. The existing conflict handler already supplies 409 and TICKET_CONFLICT, so no additional refactor was necessary.

```text
[INFO] Tests run: 125, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

### TDD-011 — Start assigned work (2026-12-18)

Issue #8, REQ-05, REQ-15, F24. Assignment can precede classification. An assignee or supervisor may start classified work once with the current version. The transition must retain the assignee and deadline, set updatedAt from Clock and reject unauthorized callers and invalid versions without mutation.

Red at `4a98e46`, using `mvn -B -ntp test`. The empty domain method allowed compilation but did not change or validate state. Three domain cases and twelve HTTP cases failed because T2 and the endpoint were missing.

```text
[ERROR]   TicketStartIntegrationTest.startsClassifiedWorkOnlyOnce:82 Status expected:<200> but was:<404>
[ERROR]   TicketStartTest.startingWorkPreservesClassificationDeadlineAndAssignee:22
expected: IN_PROGRESS
 but was: ASSIGNED
[ERROR] Tests run: 140, Failures: 15, Errors: 0, Skipped: 0
```

Green at `aa39168`, using `mvn -B -ntp clean verify`. The domain enforces the source state and classification. The transactional service checks identity, role, assignee and version. The tests read back the saved ticket and compare responses after rejected attempts.

```text
[INFO] Tests run: 140, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Refactor at `9019560`. Assignment and work start now share staff identity and missing-version checks. The assignment check order is preserved. All 140 tests passed separately on H2 and PostgreSQL 16.14. See [local verification](evidence-index.md#issue-8-local-verification).

### TDD-012 — Resolve, close and record status changes (2026-12-18)

Issue #8, REQ-05, REQ-14. Red at `f8150e0` with `mvn -B -ntp test`. The existing start endpoint rejected REOPENED with 409. History and manual resolution and closure had no endpoints. All seven new HTTP cases failed.

```text
[ERROR]   TicketLifecycleIntegrationTest.reopenedTicketHasTwoValidPaths:138->tech:74->act:70 Response status expected:<200> but was:<409>
[ERROR] Tests run: 147, Failures: 7, Errors: 0, Skipped: 0
[INFO] BUILD FAILURE
```

Green at `08a2596` with `mvn -B -ntp clean verify`. Validate actor, note and supervisor reason, allow T9 and T10 and persist ordered changes with the ticket. Reassignment leaves status history alone.

```text
[INFO] Tests run: 147, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

### TDD-013 — Hold and resume across priority changes (2026-12-18)

Issue #8, REQ-10, REQ-12. Red at `bee5501` with `mvn -B -ntp test`. Empty domain methods compiled but left the deadline unchanged and accepted illegal holds. Five HTTP cases also lacked hold and resume routes.

```text
[ERROR]   TicketLifecycleTest.resumeCreditsOnlyWorkingTimeAndRepeatingItFails:37
expected: 2026-12-22T06:30:00Z
 but was: 2026-12-21T13:30:00Z
[ERROR] Tests run: 155, Failures: 7, Errors: 0, Skipped: 0
[INFO] BUILD FAILURE
```

Green at `6243cb3` with `mvn -B -ntp clean verify`. Freeze the SLA state, record the reason and settle each segment once. The Friday HIGH to Monday CRITICAL case counts 7,200 seconds. An already breached ticket stays breached. No separate refactor was needed for the time arithmetic because both paths share creditSegment.

```text
[INFO] Tests run: 155, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

### TDD-014 — Close strictly after the third weekday (2026-12-18)

Issue #8, REQ-11, REQ-14. Red at `0ac0560` with `mvn -B -ntp test`. The calendar scaffold returned the input timestamp. The empty closing methods left expired tickets RESOLVED. Five calendar, one domain and two database cases failed.

```text
[ERROR]   TicketLifecycleTest.systemClosesOnlyAfterTheCutoffAndOnlyOnce:69
expected: CLOSED
 but was: RESOLVED
[ERROR] Tests run: 163, Failures: 8, Errors: 0, Skipped: 0
[INFO] BUILD FAILURE
```

Green at `caf7538` with `mvn -B -ntp clean verify`. Share the weekday check, preserve Istanbul time and recheck the cutoff inside an individual transaction. The job records SYSTEM once and skips later attempts. The calendar and job operate independently, so no further scheduling refactor was needed.

```text
[INFO] Tests run: 163, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

**Combined regression and refactor.** At `3af8dc5` a follow-up regression test synchronized a hold and a resolution after both version checks. Only the winner changed the row and history. This additional test passed immediately and is not counted as another Red cycle. At `6ecb70b` request records moved into the DTO package, start and resume shared a version request and the owner check became explicit. All 164 tests passed on each database. See [verification details](evidence-index.md#issue-8-local-verification).

## PR #20 review regressions

Okay Sezer reported both cases on `5da0ab8`. All scenario times use Istanbul time. Maven prints UTC instants.

### TDD-015 — DEF-006

Red at `67a8de3` with `mvn -B -ntp -Dtest=HoldPriorityRegressionTest test`. The proposed HIGH deadline of 22 December 2026 at 09:30 uses two working hours of hold credit. It awaits client confirmation for downgrades both during and after the hold. F18 covers the original intervals but leaves this recalculation open.

```text
[ERROR] Failures:
[ERROR]   HoldPriorityRegressionTest.loweringToHighDoesNotConvertWeekendHoursIntoWorkingHours:30
expected: 2026-12-22T06:30:00Z
 but was: 2026-12-31T14:30:00Z
[ERROR]   HoldPriorityRegressionTest.loweringToHighDoesNotConvertWeekendHoursIntoWorkingHours:30
expected: 2026-12-22T06:30:00Z
 but was: 2026-12-31T14:30:00Z
[INFO]
[ERROR] Tests run: 2, Failures: 2, Errors: 0, Skipped: 0
```

### TDD-016 — DEF-007

Red at `745eeed` with `mvn -B -ntp test` on H2. The HIGH deadline remained at 21:00. The state was AT_RISK immediately before each resume. F21 rules out an immediate breach caused by waiting. The full run includes the two TDD-015 failures.

```text
[ERROR] Failures:
[ERROR]   HoldPriorityRegressionTest.loweringToHighDoesNotConvertWeekendHoursIntoWorkingHours:30
expected: 2026-12-22T06:30:00Z
 but was: 2026-12-31T14:30:00Z
[ERROR]   HoldPriorityRegressionTest.loweringToHighDoesNotConvertWeekendHoursIntoWorkingHours:30
expected: 2026-12-22T06:30:00Z
 but was: 2026-12-31T14:30:00Z
[ERROR]   HoldPriorityRegressionTest.resumingAfterAnOvernightHoldDoesNotCauseABreach:47
Expecting actual:
  BREACHED
not to be equal to:
  BREACHED

[ERROR]   HoldPriorityRegressionTest.resumingAfterAnOvernightHoldDoesNotCauseABreach:47
Expecting actual:
  BREACHED
not to be equal to:
  BREACHED

[INFO]
[ERROR] Tests run: 168, Failures: 4, Errors: 0, Skipped: 0
```

**Assistance.** An AI assistant drafted the two parameterized tests and recorded the observed failures. The assertions were checked against the review examples and F21. The proposed date remains provisional. No production changes were made in either Red revision.

At `039bd81`, both TDD-016 resume times pass. When the interval from hold entry to the future deadline contains zero working minutes, the policy carries its remaining wall-clock duration forward from resume. Working-time credit is still counted separately. For the reported 18:00 hold and 21:00 deadline, three hours remain on resume. H2 and PostgreSQL 16 each ran 168 tests with two failures (both TDD-015), zero errors and zero skips. An AI assistant drafted this correction and verified both full runs against the review scenarios.


**TDD-015 Green, 20 December.** The [client decision](https://github.com/ckaemm/it-helpdesk-workflow/issues/8#issuecomment-7860963534) confirmed both existing expectations. Before the fix, both cases still returned 31 December at 17:30 Istanbul on `9289a29`. Green revision `6f87fac` measures each recorded hold on the downgraded calendar and includes an open hold through the classification time. Both cases now yield 22 December at 09:30. No further refactor was needed because the calculation reuses the existing transition history and working calendar. Separate H2 and isolated PostgreSQL 16 runs of `mvn -B -ntp clean verify` each reported 168 tests, zero failures, errors or skips, including the F18 raise and both TDD-016 resume cases.

**Assistance.** An AI assistant drafted the downgrade calculation and CH-011 records, checked the expected deadline against the client reply, reproduced the two failures and ran both full suites. The correction replaces the earlier use of mixed-priority accumulated credit in downgrade calculations.

## Dashboard (#10)

The rules were clarified in `355b471` after the independent requirement review, before any test or code was written. The tests were not changed in the Green commits.

### TDD-017 — Dashboard numbers (2026-12-21)

- **Red** (`5d1baa3`, tag `tdd-red-17`). Command: `mvn -B -ntp test`. The commit has 7 new tests and a scaffold that returns an empty summary.

  ```text
  [ERROR] DashboardSummaryTest.countsSlaStatesAtTheGivenTime:83
  expected: {"AT_RISK"=1, "BREACHED"=1, "ON_TRACK"=1}
   but was: {}
  [ERROR] Tests run: 175, Failures: 7, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```

- **Green** (`d1eec7b`). The summary goes through the tickets once, counts them and sorts the urgent tickets. All 175 tests passed.

### TDD-018 — Summary endpoint and old tickets (2026-12-21)

- **Red** (`55bac69`, tag `tdd-red-18`). Command: `mvn -B -ntp test`. The endpoint did not exist. The last test showed a real error in the code of TDD-017: a ticket with a priority but without a deadline stopped the whole summary.

  ```text
  [ERROR] DashboardIntegrationTest.rejectsRequesterWithForbidden:110 Status expected:<403> but was:<404>
  [ERROR] DashboardIntegrationTest.showsSavedTicketsAndFollowsTheClock:82 Status expected:<200> but was:<404>
  [ERROR] DashboardSummaryTest.acceptsOldTicketsThatHaveAPriorityButNoDeadline:140 NullPointer
  [ERROR] Tests run: 181, Failures: 5, Errors: 1, Skipped: 0
  [INFO] BUILD FAILURE
  ```

- **Green** (`85465ae`). Added the endpoint with the role check and handled tickets without an SLA state. All 181 tests passed.

### TDD-019 — Dashboard page (2026-12-21)

- **Red** (`44cef0c`, tag `tdd-red-19`). Command: `mvn -B -ntp test -Dtest=DashboardPageTest`. Both tests failed with 404 instead of 200, because there was no page.
- **Green** (`5c4a1c4`). Added the page. All 183 tests passed with `mvn -B -ntp clean verify`. The tests only check that the page is served and uses the endpoint. The display was checked by hand in a browser with demo tickets.

### TDD-020 — Order of the dashboard answers (2026-12-21)

Cemil Koca found this error in the [review of PR #23](https://github.com/ckaemm/it-helpdesk-workflow/pull/23#pullrequestreview-6445713390). The new test runs the script of the page with GraalJS on a very small fake page and decides the order of the answers.

- **Red** (`52ea521`, tag `tdd-red-20`). Command: `mvn -B -ntp test`. The older answer replaced the newer numbers, and a late failure hid the dashboard. The third test already passed. It checks that a failure of the newest request is still shown.

  ```text
  [ERROR] DashboardPageScriptTest.ignoresLateAnswerOfOlderRequest:45
  expected: 2
   but was: 0
  [ERROR] DashboardPageScriptTest.ignoresLateFailureOfOlderRequest:56
  Expecting value to be false but was true
  [ERROR] Tests run: 186, Failures: 2, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```

- **Green** (`f296270`). Every request gets a number, and only the newest one can change the page. All 186 tests passed with `mvn -B -ntp clean verify` on H2.

## Reopening (#9)

The rule was clarified in `6580f19` after the independent requirement review, before any test or code was written. All runs used `mvn -B -ntp test` on H2. The example ticket was resolved on Thursday 2026-12-17 at 10:00 in Istanbul, so the window ends on Tuesday 2026-12-22 at 10:00.

### TDD-021 — Reopening window (2026-12-22)

- **Red** (`aa000d9`, tag `tdd-red-21`). The commit has 8 new test cases and an empty `reopen` method.

  ```text
  [ERROR] TicketReopeningTest.ownerCanReopenExactlyAtTheEndOfTheWindow:37
  expected: REOPENED
   but was: RESOLVED
  [ERROR] TicketReopeningTest.reopeningOneSecondAfterTheWindowIsRejected:49
  Expecting code to raise a throwable.
  [ERROR] Tests run: 194, Failures: 8, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```

- **Green** (`f020d06`). The ticket checks its status and the window. The end of the window comes from the same calendar method as automatic closing. All 194 tests passed.

### TDD-022 — At most 2 reopenings (2026-12-22)

- **Red** (`47fd038`, tag `tdd-red-22`). The third reopening was accepted.

  ```text
  [ERROR] TicketReopeningTest.thirdReopeningIsRejectedInsideTheWindow:80
  Expecting code to raise a throwable.
  [ERROR] Tests run: 195, Failures: 1, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```

- **Green** (`48877f2`). The ticket rejects a reopening when it was already reopened 2 times. All 195 tests passed.

### TDD-023 — New resolution time (2026-12-22)

- **Red** (`8f7274d`, tag `tdd-red-23`). The old deadline stayed, so a ticket could be breached at the moment of its reopening. The commit also adds the SLA policy as a parameter of `reopen`.

  ```text
  [ERROR] TicketReopeningTest.resolutionTimeStartsAgainWithTheSamePriority:100
  expected: 2026-12-21T07:00:00Z
   but was: 2026-12-18T07:00:00Z
  [ERROR] TicketReopeningTest.loweredPriorityCountsFromTheReopening:111
  expected: 2026-12-22T07:00:00Z
   but was: 2026-12-18T07:00:00Z
  [ERROR] Tests run: 197, Failures: 2, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```

- **Green** (`db73fab`). The ticket stores the reopening time and gets a new deadline with the same priority. A lowered priority now counts from the reopening. All 197 tests passed.

### TDD-024 — Reopen endpoint (2026-12-22)

- **Red** (`2346908`, tag `tdd-red-24`). The endpoint did not exist, so all 10 new test cases got 404.

  ```text
  [ERROR] TicketReopeningIntegrationTest.ownerReopensTheTicket:99 Response status expected:<200> but was:<404>
  [ERROR] TicketReopeningIntegrationTest.onlyTheOwnerCanReopen:119 Response status expected:<403> but was:<404>
  [ERROR] Tests run: 207, Failures: 10, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```

- **Green** (`7f93ec7`). Added the endpoint, the owner check and `reopenCount` in the response. Closing and reopening now share one owner check, which was changed in the same commit. The service got the calendar as a new constructor parameter, so three older test classes pass it too. Their checks did not change. All 207 tests passed.

### TDD-025 — Paused time after a reopening (2026-12-22)

Cemil Koca found this error in the review of PR #31.

- **Red** (`1a82d8d`, tag `tdd-red-25`). Command: `mvn -B -ntp test -Dtest=TicketReopeningIntegrationTest`. The ticket was on hold for one hour before it was resolved and reopened.

  ```text
  [ERROR] TicketReopeningIntegrationTest.pausedTimeStartsAgainFromZero:168
  expected: 0L
   but was: 3600L
  [ERROR] Tests run: 11, Failures: 1, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```

- **Green** (`084bdc1`). Reopening sets the paused time to zero. All 221 tests passed with `mvn -B -ntp test`.

## First response (#30)

The rule was clarified in `cdc21b1` after the independent requirement review, before any test or code was written. The Red and Green runs used `mvn -B -ntp test` on H2.

TDD-027 and TDD-028 were written on 2026-12-22 and committed on 2026-12-23, after main with #9 was merged into the branch. Their Red and Green runs were repeated on the merged code before the commits, and the results below are from these runs.

### TDD-026 — First response deadline (2026-12-22)

- **Red** (`b19025c`, tag `tdd-red-26`). The commit has 8 new test cases and a method that returns no deadline. The case without a priority already passed.

  ```text
  [ERROR] FirstResponseTest.deadlineCountsFromTheCreation:44
  expected: 2026-12-21T07:15:00Z
   but was: null
  [ERROR] Tests run: 228, Failures: 7, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```

- **Green** (`848ab54`). The SLA policy calculates the deadline from the creation time with the targets of DT-2. All 228 tests passed.

### TDD-027 — First response time (2026-12-22)

- **Red** (`163ce81`, tag `tdd-red-27`). Six new test cases. The case with an old ticket already passed, because the scaffold returns no result.

  ```text
  [ERROR] FirstResponseTest.firstAssignmentIsLateOnlyAfterTheDeadline:74
  expected: 2026-12-21T08:00:00Z
   but was: null
  [ERROR] Tests run: 235, Failures: 5, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```

- **Green** (`344e8d0`). The first assignment stores its time. After that, a new priority does not change the deadline. All 235 tests passed.

### TDD-028 — First response in the API (2026-12-22)

- **Red** (`f377275`, tag `tdd-red-28`). Two new tests and two new checks in SC-1. The fields did not exist in the response.

  ```text
  [ERROR] FirstResponseIntegrationTest.savedResultStaysLateAfterAReassignment:64
  expected: "2026-12-21T08:00:00Z"
   but was: ""
  [ERROR] Tests run: 237, Failures: 3, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```

- **Green** (`516e25a`). The ticket response shows `firstResponseDeadline`, `firstResponseAt` and `firstResponseLate`. All 237 tests passed with `mvn -B -ntp clean verify`.

### TDD-029 — Tickets classified before the upgrade (2026-12-24)

Cemil Koca found this error in the review of PR #34 with an upgrade test on PostgreSQL 16. The tests clear the two columns to repeat the state after an upgrade.

- **Red** (`5b7a26e`, tag `tdd-red-29`). Command: `mvn -B -ntp test -Dtest=FirstResponseIntegrationTest`. Three new tests. The test for a ticket that was already assigned passed before the fix, it checks that its result stays unknown.

  ```text
  [ERROR] FirstResponseIntegrationTest.ticketClassifiedBeforeTheUpgradeGetsItsDeadline:89->assertFirstResponse:141 [deadline]
  expected: "2026-12-21T07:15:00Z"
   but was: null
  [ERROR] Tests run: 5, Failures: 2, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```

- **Green** (`7e04a99`). The service calculates a missing deadline when it reads a ticket that is classified and still `NEW`. The first assignment saves it. All 240 tests passed on H2.

## Classification version (#35)

All runs used the command `mvn -B -ntp test` on H2.

### TDD-030 — Old version in a classification (2026-12-24)

Two technicians see the same version of a ticket. The first one classifies it as `HIGH`. The second one sends the old version with `CRITICAL`.

- **Red** (`65a72b0`, tag `tdd-red-30`). The second classification was accepted.

  ```text
  [ERROR]   TicketControllerIntegrationTest.rejectsClassificationWithAnOldVersionAndKeepsTheTicket:251 Status expected:<409> but was:<200>
  [ERROR] Tests run: 241, Failures: 1, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```

- **Green** (`1c9e3a3`). The request has a `version` and the service compares it with the ticket, using the same method as the assignment. A missing version was still accepted. Older tests that call the service in Java now send a version, their checks did not change. All 241 tests passed.

### TDD-031 — Classification without a version (2026-12-24)

- **Red** (`bc8cd18`, tag `tdd-red-31`). A classification without a version was accepted.

  ```text
  [ERROR]   TicketControllerIntegrationTest.rejectsClassificationWithoutAVersionAndKeepsTheTicket:271 Status expected:<400> but was:<200>
  [ERROR] Tests run: 242, Failures: 1, Errors: 0, Skipped: 0
  [INFO] BUILD FAILURE
  ```

- **Green** (`0602ab3`). The version is required. Older tests that classify over HTTP and `tools/LoadCheck.java` now send a version, the checks of the tests did not change. All 242 tests passed.

**Regression tests** (`029aa37`). These tests passed the first time, so they are not Red steps. The version 0.9 gets 400. A requester or a missing role gets 403, also when the version is missing or old. The older test `rejectsClosedTicketClassificationWithConflict` now sends the current version and still gets 409. All 247 tests passed.

## Escalation (#45)

The tests and the code were written from the proposed rules of CH-014, before the client answered. The client confirmed all six rules later on the same day without changes (F30 to F35). All runs used `mvn -B -ntp test -Dtest=...` on H2. The outputs are shortened.

### TDD-032 — Escalation at the deadline (2026-12-25)

- **Red** (`c0a5286`, tag `tdd-red-32`). A HIGH and a CRITICAL ticket got no escalation time at the deadline, because the method did nothing yet.

  ```text
  [ERROR]   TicketEscalationTest.escalationTimeIsSavedOnlyOnce:50
  expected: 2026-12-21T11:01:00Z
   but was: null
  [ERROR] Tests run: 3, Failures: 3, Errors: 0, Skipped: 0
  ```

- **Green** (`b934d7c`). The first overdue check saves the time, later checks keep it. All 3 tests passed.

### TDD-033 — Tickets that are not escalated (2026-12-25)

- **Red** (`3667f18`, tag `tdd-red-33`). The first version escalated every overdue ticket, also `MEDIUM`, `LOW` and tickets that were resolved late.

  ```text
  [ERROR]   TicketEscalationTest.otherPrioritiesAreNotEscalated:49
  [ERROR]   TicketEscalationTest.resolvedTicketIsNotEscalated:60
  [ERROR] Tests run: 6, Failures: 3, Errors: 0, Skipped: 0
  ```

- **Green** (`63a40e1`). Only open tickets with `HIGH` or `CRITICAL` are escalated. All 6 tests passed.

### TDD-034 — Escalation after a reopening (2026-12-25)

- **Red** (`ed68b92`, tag `tdd-red-34`). The old escalation stayed on the ticket after the reopening.

  ```text
  [ERROR]   TicketEscalationTest.reopenedTicketCanBeEscalatedAgain:71
  expected: null
   but was: 2026-12-21T11:01:00Z
  [ERROR] Tests run: 7, Failures: 1, Errors: 0, Skipped: 0
  ```

- **Green** (`fcf872c`). The reopening removes the old time. All 7 tests passed.

### TDD-035 — Job, API and dashboard summary (2026-12-25)

- **Red** (`d4a19d1`, tag `tdd-red-35`). The job did nothing, and the answers had no `escalatedAt` field.

  ```text
  [ERROR]   EscalationIntegrationTest.dashboardListShowsTheEscalation:89
  [ERROR]   EscalationIntegrationTest.jobEscalatesOnlyTheOverdueUrgentTicketAndOnlyOnce:72
  [ERROR] Tests run: 13, Failures: 2, Errors: 0, Skipped: 0
  ```

- **Green** (`71a7028`). The job runs every minute. `DashboardSummaryTest` got the new empty field, its checks did not change. All 26 tests of the escalation and the dashboard summary passed.

### TDD-036 — Dashboard page (2026-12-25)

- **Red** (`843348c`, tag `tdd-red-36`). The last column of the list was still the SLA state.

  ```text
  [ERROR]   DashboardPageScriptTest.showsTheEscalationTime:82
  expected: "No"
   but was: "Breached"
  [ERROR] Tests run: 5, Failures: 2, Errors: 0, Skipped: 0
  ```

- **Green** (`5929072`). The list has the column "Escalated". All 5 tests of the page script passed.

**Regression tests** (`0026719`). The four tests for tickets on hold and for priority changes passed the first time, so they are not Red steps. At `5929072` all 262 tests passed: the 247 older tests and 15 new ones.

**Added after the review of PR #46** (`5a4fdab`). `EscalationIntegrationTest#oldVersionIsRejectedAfterTheEscalationAndTheReloadedVersionWorks` checks that a second run does not change the version, that the old version gets 409 and changes nothing, and that the same request works after a reload. The behavior already existed, so this is a regression test and not a Red step. All 263 tests passed on H2.

## Fault injection (#25)

This is a controlled exercise from 2026-12-22, not a real defect and not a TDD cycle. Each fault was added in its own separate copy of revision `cdc689a` and was never committed or pushed. The command was `mvn -B -ntp test` on H2.

### Fault 1: a technician can work on the ticket of another technician

Rule: only the assignee or a supervisor can change the work status (DT-1). The fault in `TicketService`:

```diff
-        if (callerRole == UserRole.TECHNICIAN && !callerId.trim().equals(ticket.getAssigneeId())) {
+        if (callerRole == UserRole.TECHNICIAN && ticket.getAssigneeId() == null) {
```

Eight tests failed, for example:

```text
[ERROR] TicketScenariosAcceptanceTest.resolvingWithoutPermissionOrNote:143
expected: 403
 but was: 200
[ERROR] TransitionPermissionIntegrationTest.followsDecisionTable:99
"RESOLVE in IN_PROGRESS by OTHER_TECHNICIAN: expected 403 but was 200"
[ERROR] Tests run: 196, Failures: 8, Errors: 0, Skipped: 0
[INFO] BUILD FAILURE
```

### Fault 2: a resolution note with 14 characters is accepted

Rule: the note has at least 15 characters (T5). The fault in `Ticket`:

```diff
-        if (trimmed.length() < 15) {
+        if (trimmed.length() < 14) {
```

One test failed:

```text
[ERROR] TicketLifecycleIntegrationTest.invalidNotesAndForbiddenActorsLeaveNoTrace
Response status expected:<400> but was:<200>
[ERROR] Tests run: 196, Failures: 1, Errors: 0, Skipped: 0
[INFO] BUILD FAILURE
```

### Result

Both faults were found. After the correct code was restored, all 196 tests passed in both copies. Only one test protects the limit of 15 characters, so its case with 14 characters must stay. The acceptance and permission tests of #25 passed the first time because the rules already existed. Fault 1 shows that they can fail.
