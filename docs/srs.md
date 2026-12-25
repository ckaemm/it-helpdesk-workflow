# Software Requirements Specification

IT Help Desk and Service Request Workflow

| Item | Value |
|---|---|
| Version | 1.6 (client decisions and status update) |
| Date | 2026-12-24 |
| Authors | Okay Sezer (baseline), Cemil Koca (#8) |
| Issues | #2, #8 |
| Based on | [proposal.md](proposal.md), [elicitation.md](elicitation.md) |

## 1. Introduction

### 1.1 Purpose

This document describes what the help desk system must do. The team uses it to write tests and code, and the client representative uses it to check that the rules are correct.

### 1.2 Scope

The client is a simulated University IT Unit. Today requests arrive by e-mail, WhatsApp and phone, and they are hard to track. The system stores every request as a ticket and controls its life from creation to closing.

The first version includes:

- ticket creation
- classification (category and priority)
- assignment to one technician
- status transitions with role rules, a resolution note and limited reopening
- deadlines and a basic dashboard

The first version does not include:

- automatic machine diagnosis
- e-mail and SMS messages
- login with university accounts (SSO)
- statistics per building, user satisfaction and monthly average resolution time
- e-mail or SMS alerts for escalated tickets (the escalation itself is REQ-16)

### 1.3 Stakeholders

| Stakeholder | Uses the system | Main interest |
|---|---|---|
| Requester (student or staff) | Yes | Report a problem easily, see its status, reopen it if it is not fixed |
| Technician | Yes | Clear list of work, one owner per ticket, fair time measurement |
| Supervisor (IT unit manager) | Yes | See overdue work and workload, assign critical tickets |
| Department or lab coordinator | No, affected non-user | Classrooms and labs work before the lecture starts |

### 1.4 Glossary

| Term | Meaning |
|---|---|
| Ticket | The record of one request or fault |
| Owner | The requester who created the ticket |
| Assignee | The technician who is responsible for the ticket |
| Classification | Setting the category and the priority of a ticket |
| Category | `ACCOUNT`, `NETWORK`, `HARDWARE`, `SOFTWARE` or `OTHER` |
| Priority | `LOW`, `MEDIUM`, `HIGH` or `CRITICAL` |
| Open ticket | A ticket that is not `RESOLVED` or `CLOSED` |
| Resolution note | Text that explains how the problem was solved |
| First response | The first assignment of the ticket. It shows the requester that somebody took the request |
| Working hours | Monday to Friday, 08:30-12:30 and 13:30-17:30, which is 8 hours per day |
| Business day | Monday to Friday. Public holidays are not handled in the first version |
| SLA | The target times for first response and resolution |
| At risk | 30 minutes or less are left until the resolution deadline |
| Breached | The resolution deadline is reached and the ticket is not resolved |
| Reopening window | 3 business days after the ticket was resolved |

### 1.5 Assumptions

| ID | Assumption |
|---|---|
| AS-1 | The caller's role and user ID are sent with each request. There is no real login in the first version. |
| AS-2 | The system does not know the lecture timetable. A person chooses the priority. |
| AS-3 | Public holidays are not handled. Only Saturday and Sunday are skipped. |
| AS-4 | All working hours use one time zone, Europe/Istanbul. Times are stored in UTC. |
| AS-5 | Only synthetic data is used. |
| AS-6 | The first version has no list of users. The system cannot check that a technician ID belongs to a real technician, so it accepts every ID with a valid format. |

### 1.6 Change history

| Version | Date | Author | Change |
|---|---|---|---|
| 1.0 (draft) | 2026-12-16 | Okay Sezer | First version for review |
| 1.1 | 2026-12-18 | Cemil Koca | Round 7, CH-008 to CH-010, DT-1 and shared time boundaries |
| 1.2 | 2026-12-20 | Cemil Koca | Applied the client decision on downgrade credit to REQ-03 and REQ-10 (CH-011). |
| 1.3 | 2026-12-21 | Okay Sezer | Clear counting and sorting rules for the dashboard (REQ-07, TD-9) |
| 1.4 | 2026-12-22 | Okay Sezer | Assignee and priority changes after a reopening (REQ-06) |
| 1.5 | 2026-12-22 | Okay Sezer | Priority changes and tickets outside working hours for the first response (REQ-08, TD-10) |
| 1.6 | 2026-12-24 | Okay Sezer | Client decisions on TD-7, TD-9 and TD-10, and the current status of the requirements. No rule changed |
| 1.7 (draft) | 2026-12-25 | Okay Sezer | Proposed escalation of overdue urgent tickets (REQ-16, CH-014) |

## 2. User requirements

| ID | Requirement | Source | System requirements |
|---|---|---|---|
| UR-01 | A requester can report a problem and get one record for it. | Q1, EC-01 | REQ-01 |
| UR-02 | Users can see the current status and history of a ticket. | Q1, proposal §4 | REQ-13, REQ-14 |
| UR-03 | Every ticket that is being worked on has exactly one responsible technician. | Q1, Q2, EC-02, EC-03, EC-04 | REQ-02, REQ-15 |
| UR-04 | Urgent problems, especially faults that stop a lecture, are handled first. | Q9, F1, F6, EC-05, EC-06 | REQ-03, REQ-04, REQ-08 |
| UR-05 | A ticket is resolved only by an allowed person and with an explanation. | Proposal §6 (C4), Q7 | REQ-05 |
| UR-06 | A requester can reopen a ticket if the problem is not fixed, within fair limits. | Q6, EC-11, EC-12, EC-26 | REQ-06, REQ-11 |
| UR-07 | The supervisor can see overdue tickets and the workload of the technicians. | Q10, EC-16, EC-17 | REQ-07, REQ-12 |
| UR-08 | Time is measured fairly, so a technician is not blamed for nights, weekends or waiting time. | Q5, F3, EC-09, EC-10 | REQ-09, REQ-10 |

## 3. System requirements

Attributes used for every requirement:

- **Priority:** Must, Should or Could.
- **Status:** Proposed (awaiting review), Approved (client decision recorded, implementation pending), In review (code is in an open PR), Implemented (merged).
- **Error codes:** 400 for invalid input, 403 when the caller is not allowed, 404 for an unknown ticket, 409 when the current state of the ticket does not allow the action.

### REQ-01: Ticket creation

| Attribute | Value |
|---|---|
| ID | REQ-01 |
| Statement | The system shall create a ticket from a title, a description and a requester ID, set its status to `NEW`, and store the creation time. |
| Classification | Functional |
| Source | UR-01, EC-01, proposal §10 |
| Rationale | Requests are lost today because there is no single record. |
| Priority | Must |
| Dependencies | None |
| Status | Implemented (#3, PR #7) |
| Version | 1.0 |
| Verification | Unit and integration test (`TicketCreationTest`, `TicketControllerIntegrationTest`) |
| Boundaries and exceptions | Blank or missing fields are rejected with 400. Maximum lengths after trimming are 200 (title), 2000 (description) and 100 (requester ID). The exact limit is accepted, one more character is rejected with 400. |

### REQ-02: Assignment

| Attribute | Value |
|---|---|
| ID | REQ-02 |
| Statement | The system shall let a technician assign a `NEW` ticket to themselves, and let a supervisor assign or reassign a ticket to any technician. A ticket shall have at most one assignee. |
| Classification | Functional, business rule |
| Source | UR-03, EC-02, EC-03, EC-04 |
| Rationale | Two technicians sometimes work on the same fault today. |
| Priority | Must |
| Dependencies | REQ-01, REQ-15 |
| Status | Implemented (#5, PR #18) |
| Version | 1.0 |
| Verification | Unit and integration test |
| Boundaries and exceptions | The first assignment changes `NEW` to `ASSIGNED`. Reassignment replaces the old assignee and keeps the status. A requester gets 403. A technician who assigns to somebody else gets 403. A technician who takes a ticket that already has an assignee gets 403 with the current version and 409 with an old version, see the check order under DT-1. A supervisor cannot assign `RESOLVED` and `CLOSED` tickets (409). |

### REQ-03: Resolution deadline and breach

| Attribute | Value |
|---|---|
| ID | REQ-03 |
| Statement | The system shall calculate a resolution deadline from the priority when a ticket is classified, and shall mark an unresolved ticket as breached when the deadline is reached. |
| Classification | Functional, business rule |
| Source | UR-04, EC-07, EC-19, EC-22, CH-011, proposal §10 |
| Rationale | The unit cannot measure its response commitments today. |
| Priority | Must |
| Dependencies | REQ-04, REQ-09, REQ-10 |
| Status | Implemented (#6, PR #19). Downgrade rule implemented in #8 (PR #20) |
| Version | 1.2 |
| Verification | Fixed-time tests, including both downgrade cases in TDD-015 |
| Boundaries and exceptions | Targets are in decision table DT-2. One second before the deadline the ticket is not breached, exactly at the deadline it is breached. A ticket resolved before the deadline is never breached. An unclassified ticket has no resolution deadline. If the priority is raised, the new time counts from the moment of the change, but the deadline never moves later. If the priority is lowered, the deadline is calculated again from the first classification time, including hold credit under the new priority as specified in REQ-10. The deadline never moves earlier. If the deadline has already passed, a priority change does not move it (TD-8). Example: a ticket is classified as `HIGH` on Monday 2026-12-21 at 09:00 and raised to `CRITICAL` at 13:30. The new deadline is 17:30 on the same day. Example for a lowered priority: a ticket is `LOW` since Monday 2026-12-21 at 08:30, `HIGH` since Wednesday at 10:00 (deadline Thursday at 10:00) and `MEDIUM` since Wednesday at 11:00. The deadline stays on Thursday at 10:00. After a reopening the time starts again from the reopening time (TD-3). |

### REQ-04: Classification

| Attribute | Value |
|---|---|
| ID | REQ-04 |
| Statement | The system shall let a technician or supervisor set the category and the priority of a ticket. |
| Classification | Functional, business rule |
| Source | UR-04, EC-05, EC-06, proposal §6 (C2) |
| Rationale | The priority decides which work comes first and sets the deadline. |
| Priority | Must |
| Dependencies | REQ-01 |
| Status | Implemented (#4, PR #11), see the closed ticket rule in section 10 |
| Version | 1.0 |
| Verification | Unit and integration test (`TicketClassificationTest`) |
| Boundaries and exceptions | Both fields are required, otherwise 400. A requester or a missing role gets 403. An unknown role name, category or priority gets 400. A `CLOSED` ticket cannot be classified (409). Rule for classroom faults: `CRITICAL` if there is a lecture now or within 30 minutes, otherwise `HIGH`. The user applies this rule, the system does not check it (AS-2). |

### REQ-05: Status transitions and resolution note

| Attribute | Value |
|---|---|
| ID | REQ-05 |
| Statement | The system shall allow only the status transitions in decision table DT-1, and shall require a resolution note of 15–2,000 characters when a ticket is resolved. |
| Classification | Functional, business rule |
| Source | UR-05, EC-13, EC-20, EC-24, EC-25, CH-009, proposal §6 (C4) |
| Rationale | Free text statuses and missing explanations make the current list useless. |
| Priority | Must |
| Dependencies | REQ-02 |
| Status | Implemented (#8, PR #20) |
| Version | 1.1 |
| Verification | Unit test for every row of DT-1, integration test |
| Boundaries and exceptions | Missing or blank required reasons and invalid notes give 400 with no change. A wrong role, or a technician who is not the assignee, gets 403. A transition that is not in DT-1 gets 409. Count note length after trimming. Starting work without classification gives 409. |

### REQ-06: Reopening limits

| Attribute | Value |
|---|---|
| ID | REQ-06 |
| Statement | The system shall let the owner reopen a `RESOLVED` ticket within 3 business days after it was resolved, at most 2 times. |
| Classification | Functional, business rule |
| Source | UR-06, EC-11, EC-12, EC-26 |
| Rationale | Unfixed problems must come back, but old tickets must not stay open forever. |
| Priority | Must |
| Dependencies | REQ-05, REQ-09 |
| Status | Implemented (#9, PR #31) |
| Version | 1.2 |
| Verification | Unit test with a fixed clock |
| Boundaries and exceptions | Exactly at the end of the window reopening is accepted, one second later it is rejected with 409. The third reopening is also rejected with 409. In both cases the message tells the user to open a new ticket. `CLOSED` tickets cannot be reopened (409). Other users get 403. All conditions are in DT-3. The ticket keeps its assignee. If the priority changes after a reopening, the rules of REQ-03 apply and the time counts from the reopening instead of the first classification. |

### REQ-07: Dashboard

| Attribute | Value |
|---|---|
| ID | REQ-07 |
| Statement | The system shall show the number of tickets by status, priority and SLA state, the list of open critical and breached tickets, and the number of open tickets per technician. The dashboard shall distinguish ON_HOLD from active work even when SLA states match. |
| Classification | Functional |
| Source | UR-07, EC-16, EC-17, EC-21, EC-23, proposal §6 (C5) |
| Rationale | The supervisor needs to see problems at a glance. |
| Priority | Must |
| Dependencies | REQ-02, REQ-03, REQ-12 |
| Status | Implemented (#10, PR #23) |
| Version | 1.2 |
| Verification | Integration test, demonstration |
| Boundaries and exceptions | Breached critical tickets are shown in red. With no tickets all counts are 0. Tickets without a priority are counted as unclassified. Only technicians and supervisors can read the summary, a requester or a missing role gets 403. The number by status counts all tickets. All other numbers and lists count only open tickets, which are all tickets that are not `RESOLVED` or `CLOSED`. A ticket that is `ON_HOLD` is counted under its frozen SLA state, and a separate number per SLA state shows how many are on hold. The list of critical and breached tickets also contains tickets on hold. Its order is: breached `CRITICAL` tickets, other breached tickets, remaining `CRITICAL` tickets, and the earliest deadline first inside each group. A ticket that was classified before the deadline was added (#6) has no SLA state. It is counted by priority, but not by SLA state, and it comes last in its group. |

### REQ-08: First response target

| Attribute | Value |
|---|---|
| ID | REQ-08 |
| Statement | The system shall calculate a first response deadline from the creation time and the priority, and shall record the time of the first assignment as the first response. |
| Classification | Functional, business rule |
| Source | UR-04, EC-08 |
| Rationale | Users call again when they do not know that their request was seen. |
| Priority | Should |
| Dependencies | REQ-02, REQ-04, REQ-09 |
| Status | Implemented (#30, PR #34) |
| Version | 1.1 |
| Verification | Unit test with a fixed clock |
| Boundaries and exceptions | Targets are in DT-2. A response exactly at the deadline is on time, one second later it is late. The deadline is known only after classification, but the time always counts from the creation. If the target time has already passed at the classification, the response is late at once. A `HIGH` ticket created on Monday at 22:00 has its deadline on Tuesday at 09:30. If the priority changes before the first assignment, the deadline is calculated again from the creation time. After the first assignment and the first classification the result stays fixed (TD-10). A later reassignment does not change the recorded response time. A ticket that was classified but not assigned before this function existed gets its deadline from its creation time and priority. Tickets that were assigned before this function existed have no recorded response and no result. |

### REQ-09: Working hours

| Attribute | Value |
|---|---|
| ID | REQ-09 |
| Statement | The system shall count time 24 hours a day for `CRITICAL` tickets, and only in working hours for all other priorities. |
| Classification | Domain rule |
| Source | UR-08, EC-09, F14 |
| Rationale | A fault reported in the evening must not be overdue in the morning. |
| Priority | Must |
| Dependencies | None |
| Status | Implemented (#6, PR #19) |
| Version | 1.0 |
| Verification | Unit test with a fixed clock |
| Boundaries and exceptions | Time outside working hours counts from the start of the next working interval (08:30 or 13:30). Example for the lunch break: `HIGH` classified on Monday 2026-12-21 at 13:00 starts counting at 13:30 on the same day and has its deadline on Tuesday 2026-12-22 at 12:30. `CRITICAL` counts during the break too. Example for the weekend: `HIGH` (8 working hours) classified on Friday 2026-12-18 at 16:30 has its deadline on Monday 2026-12-21 at 16:30. The lunch break 12:30-13:30 is not counted. |

### REQ-10: Pause on hold

| Attribute | Value |
|---|---|
| ID | REQ-10 |
| Statement | The system shall stop the resolution time while a ticket is `ON_HOLD`, and shall move the deadline by the paused time when work continues. |
| Classification | Functional, business rule |
| Source | UR-08, EC-10, EC-23, CH-008, CH-011 |
| Rationale | Waiting for a part or for the user is not the technician's fault. |
| Priority | Must |
| Dependencies | REQ-03, REQ-05, REQ-09 |
| Status | Implemented (#8, PR #20, using the calendar from #6) |
| Version | 1.2 |
| Verification | Unit test with a fixed clock |
| Boundaries and exceptions | Split each hold at priority changes and count each segment under REQ-09 using its own priority. Sum each segment once, including across repeated holds. HIGH from Friday 16:30 to Monday 08:30 plus CRITICAL to 09:30 gives 2 hours. Freeze remaining time and SLA state during the hold. Elapsed time alone cannot trigger a breach. On a downgrade, recalculate prior holds and the elapsed part of any open hold under the new priority calendar. Count the rest of an open hold once on resume. A CRITICAL hold from Friday 18 December 2026 at 16:30 to Monday at 09:30 earns two HIGH working hours. Lowering to HIGH on Monday at 09:00 during the hold or at 10:00 after resume gives Tuesday 22 December at 09:30 in both cases when the first classification was at hold entry. After a reopening the paused time starts again from zero. A ticket that was breached before the pause stays breached. |

### REQ-11: Automatic closing

| Attribute | Value |
|---|---|
| ID | REQ-11 |
| Statement | The system shall close a `RESOLVED` ticket automatically when the reopening window ends and the owner did not react. |
| Classification | Functional, business rule |
| Source | UR-06, EC-14, EC-26 |
| Rationale | Many users do not confirm the solution. |
| Priority | Should |
| Dependencies | REQ-05, REQ-06 |
| Status | Implemented (#8, PR #20) |
| Version | 1.1 |
| Verification | Unit test with a fixed clock, integration test |
| Boundaries and exceptions | For automatic closure and reopening, count the next three weekdays after resolution, keeping the Europe/Istanbul local time. Friday or Saturday at 20:00 gives Wednesday 20:00. A ticket is not automatically closed before or exactly at the cutoff. Reopening after it fails even before the job runs. It is closed at most 10 minutes after it. Running the closing job twice has no extra effect. |

### REQ-12: At risk state

| Attribute | Value |
|---|---|
| ID | REQ-12 |
| Statement | The system shall mark an open ticket as at risk when 30 minutes or less are left until its resolution deadline. |
| Classification | Functional |
| Source | UR-07, EC-15, EC-23 |
| Rationale | The team can react before the deadline is missed. |
| Priority | Should |
| Dependencies | REQ-03, REQ-09 |
| Status | Base calculation implemented in #6. Hold behavior implemented in #8 (PR #20). Shown on the dashboard in #10 (PR #23) |
| Version | 1.1 |
| Verification | Unit test with a fixed clock |
| Boundaries and exceptions | During ON_HOLD retain the entry state, including AT_RISK or BREACHED. Outside a hold, 31 minutes left: on track. Exactly 30 minutes left: at risk. Deadline reached: breached. The 30 minutes are counted like the deadline (REQ-09): working minutes for `HIGH`, `MEDIUM` and `LOW`, normal minutes for `CRITICAL`. Example: a `HIGH` ticket with its deadline on Tuesday at 08:45 is at risk from Monday at 17:15. |

### REQ-13: Viewing tickets

| Attribute | Value |
|---|---|
| ID | REQ-13 |
| Statement | The system shall return one ticket by its ID and shall return the list of tickets. |
| Classification | Functional |
| Source | UR-02, EC-24, proposal §4 |
| Rationale | Users must be able to check a request without calling. |
| Priority | Must |
| Dependencies | REQ-01 |
| Status | Implemented (#3, PR #7) |
| Version | 1.0 |
| Verification | Integration test (`TicketControllerIntegrationTest`) |
| Boundaries and exceptions | An unknown ID gives 404. With no tickets the list is empty and the result is still 200. |

### REQ-14: Status history

| Attribute | Value |
|---|---|
| ID | REQ-14 |
| Statement | The system shall store the old status, the new status, the user and the time for every status change. |
| Classification | Functional |
| Source | UR-02, EC-24, proposal §4 |
| Rationale | The unit needs proof when a user says a request was ignored. |
| Priority | Should |
| Dependencies | REQ-05 |
| Status | Implemented (#8, PR #20), reopening in #9 (PR #31) |
| Version | 1.1 |
| Verification | Integration test |
| Boundaries and exceptions | History must show hold and supervisor closure reasons. A rejected transition creates no history entry. Automatic closing is stored with the user `SYSTEM`. Entries cannot be edited or deleted. |

### REQ-15: Simultaneous changes

| Attribute | Value |
|---|---|
| ID | REQ-15 |
| Statement | When two users change the same version of a ticket, the system shall accept the first change and reject the second one. |
| Classification | Functional, data integrity |
| Source | UR-03, Q1, EC-04 |
| Rationale | Two technicians must not believe that they own the same ticket. |
| Priority | Must |
| Dependencies | REQ-01 |
| Status | Implemented for assignment (PR #18), the #8 transitions (PR #20), reopening (PR #31) and classification (PR #40) |
| Version | 1.0 |
| Verification | Unit test with an old version, integration test with two parallel requests and a database |
| Boundaries and exceptions | A changing request sends the `version` that the user has seen. An old version gets 409. A missing version, or one that is not a whole number (for example 0.9), gets 400. If two requests pass this check at the same time, the version check of the database rejects the second one, also with 409. The rejected user must reload the ticket. The rejected change leaves no partial data. |

### REQ-16: Escalation of overdue urgent tickets

| Attribute | Value |
|---|---|
| ID | REQ-16 |
| Statement | The system shall escalate a `HIGH` or `CRITICAL` ticket to the supervisor once when its resolution deadline passes before it is resolved, and shall save the time of the escalation. |
| Classification | Functional, business rule |
| Source | UR-04, UR-07, Q8, F7, CH-014 |
| Rationale | The supervisor must see urgent tickets that nobody solved in time. |
| Priority | Should |
| Dependencies | REQ-03, REQ-07, REQ-10 |
| Status | Proposed (#45), the client has not confirmed the details yet |
| Version | 0.1 |
| Verification | Unit test with a fixed clock, integration test |
| Boundaries and exceptions | The escalation happens at most 10 minutes after the deadline. A ticket exactly at its deadline is overdue. `MEDIUM` and `LOW` tickets are not escalated. A second run does not change the saved time. A ticket on hold is escalated only if it was overdue before the hold. If the priority is lowered later, the escalation stays visible. An overdue ticket that is raised to `HIGH` or `CRITICAL` is escalated. A reopening removes the old escalation, and the ticket can be escalated again. The escalation is shown in the ticket and on the dashboard. No e-mail or SMS is sent. The escalation changes the version of the ticket, so a user who opened the ticket before it gets 409 and must load it again. |

## 4. Non-functional requirements

Test environment for all values: the application and PostgreSQL run with Docker Compose on one laptop with at least 4 CPU cores and 8 GB RAM. The values are proposed by the team and must be confirmed by the client.

| ID | Type | Requirement | Workload and condition | Threshold | Verification | Priority |
|---|---|---|---|---|---|---|
| NFR-01 | Performance | Creating a ticket and reading one ticket shall be fast enough for daily work. | 10,000 stored tickets, 20 users at the same time, 5 minutes | 95% of the requests finish in 500 ms or less, fewer than 1% fail | Load test | Should |
| NFR-02 | Performance | The dashboard summary shall load quickly. | 10,000 stored tickets, 100 requests one after another | 95% of the requests finish in 1 second or less | Load test | Should |
| NFR-03 | Reliability | Saved tickets shall survive an application crash. | 1,000 tickets are created, then the application container is killed and started again | All 1,000 tickets are still there and `/health` reports `UP` within 60 seconds | Recovery test | Must |
| NFR-04 | Security | Actions that are not allowed shall be blocked. | Every transition in DT-1 is tried with every role | 100% of the not allowed combinations are rejected and the ticket does not change | Automated tests | Must |
| NFR-05 | Maintainability | The business rules shall be well tested. | `domain` and `service` packages, measured by JaCoCo in CI | Line coverage is 80% or more | Coverage report | Must |
| NFR-06 | Portability | A new person shall be able to start the system with the README. | Clean checkout, Docker already installed, normal internet connection | The system runs in 15 minutes or less without help | Independent setup attempt | Should |

## 5. Decision tables

### DT-1: Status transitions

| # | From | To | Who | Extra condition |
|---|---|---|---|---|
| T1 | `NEW` | `ASSIGNED` | Technician (only to themselves), Supervisor | Assignee is set |
| T2 | `ASSIGNED` | `IN_PROGRESS` | Assignee, Supervisor | Category and priority set. Assignment itself does not require them |
| T3 | `IN_PROGRESS` | `ON_HOLD` | Assignee, Supervisor | Nonblank hold reason |
| T4 | `ON_HOLD` | `IN_PROGRESS` | Assignee, Supervisor | None |
| T5 | `IN_PROGRESS` | `RESOLVED` | Assignee, Supervisor | Resolution note of 15–2,000 characters |
| T6 | `RESOLVED` | `CLOSED` | Owner, Supervisor | Supervisor must give a nonblank reason. Owner confirmation needs none |
| T7 | `RESOLVED` | `CLOSED` | System | Reopening window ended |
| T8 | `RESOLVED` | `REOPENED` | Owner | See DT-3 |
| T9 | `REOPENED` | `IN_PROGRESS` | Assignee, Supervisor | None |
| T10 | `REOPENED` | `RESOLVED` | Assignee, Supervisor | Resolution note of 15–2,000 characters |

Every other transition is rejected with 409. `CLOSED` is the final state.

**Reassignment** is not a transition. Only a supervisor can replace the assignee, and only when the ticket is not `RESOLVED` or `CLOSED`. The status does not change. For example, a ticket that is `ON_HOLD` stays `ON_HOLD` after a reassignment.

**403 or 409 when a ticket is assigned.** Every ticket response contains a `version` number, and the assign request sends back the `version` that the user has seen. The checks run in this order:

| Step | Check | Result if it fails |
|---|---|---|
| 1 | The ticket exists | 404 |
| 2 | The caller is a technician or a supervisor and the request has an `X-User-Id` | 403 |
| 3 | The technician ID and the `version` are in the request. The ID is not blank and has at most 100 characters, and the `version` is a whole number | 400 |
| 4 | A technician assigns only to themselves | 403 |
| 5 | The sent `version` is the current version | 409 |
| 6 | A technician takes only a ticket that has no assignee | 403 |
| 7 | The status is not `RESOLVED` or `CLOSED` | 409 |

So a technician who sees the current ticket and tries to take it from somebody else gets 403. When two technicians take the same `NEW` version at the same time, one succeeds and the other one gets 409 (SC-3).

### DT-2: Priority and target times

| Priority | First response | Resolution | Time counts |
|---|---|---|---|
| `CRITICAL` | 15 minutes | 4 hours | 24 hours a day, every day |
| `HIGH` | 1 hour | 8 hours | Working hours |
| `MEDIUM` | 4 hours | 16 hours | Working hours |
| `LOW` | 4 hours | 40 hours | Working hours |

### DT-3: Reopening

Y = yes, N = no, - = not important. The conditions are checked from top to bottom.

| | R1 | R2 | R3 | R4 | R5 |
|---|---|---|---|---|---|
| Caller is the owner | N | Y | Y | Y | Y |
| Status is `RESOLVED` | - | N | Y | Y | Y |
| Inside the 3 business day window | - | - | N | Y | Y |
| Reopened fewer than 2 times | - | - | - | N | Y |
| **Result** | 403 | 409 | 409, open a new ticket | 409, open a new ticket | `REOPENED`, count + 1 |

## 6. Form-based specifications

### FS-1: Resolve a ticket (REQ-05)

| Field | Description |
|---|---|
| Function | Resolve a ticket |
| Description | Marks the work as finished and stores how the problem was solved |
| Inputs | Ticket ID, resolution note, version, user ID, role |
| Source | The assignee or a supervisor, through the REST API |
| Outputs | The updated ticket, or an error |
| Destination | Caller and database |
| Action | 1. Find the ticket (404 if unknown). 2. Check the role and the assignee (403), then the version (400 if missing, 409 if stale). 3. Check that the status is `IN_PROGRESS` or `REOPENED` (409). 4. Check that the trimmed note has 15–2,000 characters (400). 5. Set the status to `RESOLVED`, store the note and the time from the clock. 6. Add a history entry. |
| Requires | Clock, ticket repository |
| Precondition | The ticket has an assignee and is `IN_PROGRESS` or `REOPENED` |
| Postcondition | The status is `RESOLVED` and the note and the resolution time are stored. After an error nothing is changed |
| Side effects | The resolution time stops and the reopening window starts |

### FS-2: Reopen a ticket (REQ-06)

| Field | Description |
|---|---|
| Function | Reopen a ticket |
| Description | Returns a resolved ticket to the technician because the problem is not fixed |
| Inputs | Ticket ID, version, user ID, role |
| Source | The owner of the ticket, through the REST API |
| Outputs | The updated ticket, or an error |
| Destination | Caller and database |
| Action | 1. Find the ticket (404 if unknown). 2. Check the owner (403), then the version (400 if missing, 409 if stale). 3. Check the other conditions of DT-3 in order. 4. Set the status to `REOPENED` and increase the reopening count by 1. 5. Start a new resolution deadline with the same priority. 6. Add a history entry. |
| Requires | Clock, working hours calendar, ticket repository |
| Precondition | The ticket is `RESOLVED`, the window is open and the count is less than 2 |
| Postcondition | The status is `REOPENED`, the count is 1 or 2, and the assignee is the same. After an error nothing is changed |
| Side effects | The ticket is counted as open on the dashboard again |

## 7. Scenarios and acceptance criteria

### SC-1: Normal flow, projector fault

**Start:** no ticket exists. It is Monday 2026-12-21, 10:00. Room B-104 has a lecture at 14:00.

1. At 10:00 a staff member creates the ticket "Projector in B-104 does not turn on". The status is `NEW`.
2. At 10:05 a technician sets the category `HARDWARE` and the priority `HIGH`, because the lecture is more than 30 minutes away. The first response deadline is 11:00 and the resolution deadline is Tuesday 2026-12-22 at 10:05.
3. At 10:10 the technician assigns the ticket to themselves. The status is `ASSIGNED` and the first response is on time.
4. At 10:15 the technician starts work. The status is `IN_PROGRESS`.
5. At 11:30 the technician resolves the ticket with the note "Lamp replaced and tested". The status is `RESOLVED`.
6. At 11:45 the owner confirms the solution.

**End:** the ticket is `CLOSED`, it is not breached, and its history has 4 entries.

Acceptance criteria:

- **Given** a `NEW` ticket classified as `HIGH` on 2026-12-21 at 10:05, **when** the deadline is calculated, **then** it is 2026-12-22 at 10:05.
- **Given** a ticket that is `IN_PROGRESS`, **when** its assignee resolves it with the note "Lamp replaced and tested", **then** the status is `RESOLVED` and the note is stored.

### SC-2: Exception flow, reopening too late

**Start:** the ticket was resolved on Thursday 2026-12-17 at 10:00 and was never reopened. The window ends on Tuesday 2026-12-22 at 10:00.

1. On Tuesday at 10:00:01 the owner tries to reopen the ticket.
2. The system sees that the window has ended.
3. The system rejects the request with 409 and says that a new ticket is needed.

**End:** the ticket is not reopened and the reopening count is still 0. The status is `RESOLVED`, or `CLOSED` if the closing job has already run.

Acceptance criteria:

- **Given** this ticket, **when** the owner reopens it on 2026-12-22 at 10:00:00, **then** the status is `REOPENED` and the count is 1.
- **Given** this ticket, **when** the owner reopens it on 2026-12-22 at 10:00:01, **then** the result is 409 and the count stays 0.
- **Given** a `RESOLVED` ticket that was reopened 2 times, **when** the owner reopens it inside the window, **then** the result is 409.

### SC-3: Concurrent flow, two technicians take the same ticket

**Start:** one ticket is `NEW` and has no assignee. Technicians A and B both have it open on their screens.

1. A and B press "take" at almost the same time.
2. The system saves the request of A first. The status is `ASSIGNED` and the assignee is A.
3. The request of B is based on the old version of the ticket, so the system rejects it with 409.
4. B reloads the ticket and sees that A is the assignee.

**End:** the ticket is `ASSIGNED` to A only. The history has one entry.

Acceptance criteria:

- **Given** a `NEW` ticket, **when** two technicians take the same version at the same time, **then** exactly one request succeeds and the other one gets 409.
- **Given** a ticket that is assigned to A, **when** B sends the current version and tries to take it, **then** the result is 403 and A is still the assignee.
- **Given** the same case, **when** both requests are finished, **then** the ticket has exactly one assignee.

### SC-4: Exception flow, resolving without permission or note

**Start:** the ticket is `IN_PROGRESS` and assigned to technician A.

1. The owner tries to resolve the ticket. The system answers with 403.
2. Technician B, who is not the assignee, tries to resolve it. The system answers with 403.
3. Technician A tries to resolve it with an empty note. The system answers with 400.

**End:** the ticket is still `IN_PROGRESS` and has no new history entry.

Acceptance criteria:

- **Given** this ticket, **when** a requester resolves it, **then** the result is 403 and the status does not change.
- **Given** this ticket, **when** the assignee resolves it with a blank note, **then** the result is 400 and the status does not change.

## 8. High-level architecture

### 8.1 Parts and responsibilities

| Part | Responsibility |
|---|---|
| Controller | Receives HTTP requests, returns results and error codes. Has no business rules |
| Service | Runs one use case in one transaction and checks the role |
| Domain | Ticket, statuses and business rules. Can be tested without Spring |
| Working hours calendar | Adds working time and business days to a time |
| Repository | Saves and loads tickets |
| Clock | Gives the current time. Tests use a fixed clock |
| Closing job | Runs regularly and closes tickets after the reopening window |
| Escalation job | Runs regularly and escalates overdue urgent tickets (REQ-16) |
| Dashboard page | Simple web page that shows the summary |
| PostgreSQL | Stores the data |

Direction of calls: controller → service → domain and repository → database.

### 8.2 Interfaces

| Interface | Purpose | Status |
|---|---|---|
| `POST /api/tickets` | Create a ticket | Implemented |
| `GET /api/tickets/{id}` | Read one ticket | Implemented |
| `GET /api/tickets` | List tickets | Implemented |
| `PATCH /api/tickets/{id}/classify` | Set category and priority | Implemented (PR #11) |
| `PATCH /api/tickets/{id}/assign` | Assign or reassign a ticket | Implemented (PR #18) |
| `PATCH /api/tickets/{id}/start` with version and caller headers | Start assigned or reopened work | Implemented (PR #20) |
| `PATCH /api/tickets/{id}/hold` and `/resume` | Pause with a reason or resume work | Implemented (PR #20) |
| `PATCH /api/tickets/{id}/resolve` and `/close` | Resolve with a note or close a resolved ticket | Implemented (PR #20) |
| `GET /api/tickets/{id}/history` | Ordered status changes with actor, time and applicable reason | Implemented (PR #20) |
| `PATCH /api/tickets/{id}/reopen` with version and caller headers | Reopen a resolved ticket (REQ-06) | Implemented (PR #31) |
| `GET /api/dashboard/summary` | Dashboard numbers | Implemented (#10, PR #23) |
| `GET /health` | Health check | Implemented |
| Header `X-User-Role` | Role of the caller | Implemented (PR #11) |
| Header `X-User-Id` | ID of the caller, needed for owner and assignee checks | Implemented for assignment (PR #18), the #8 transitions (PR #20) and reopening (PR #31) |

### 8.3 Architecture decisions

| ID | Decision | Alternative | Why | Trade-off |
|---|---|---|---|---|
| AD-1 | One Spring Boot application with layers | Microservices | Three people and a short deadline. One application is easier to test and deploy | Parts cannot be scaled or deployed separately |
| AD-2 | The time comes from an injected `Clock` | Reading the system time directly | Deadlines and limits can be tested at the exact second | Every class that needs time must receive the clock |
| AD-3 | Version number on the ticket (optimistic locking) | Locking the row in the database | Conflicts are rare, and nobody has to wait for a lock | The second user must reload and try again |
| AD-4 | The deadline is saved on the ticket, the SLA state is calculated when a ticket is read | Saving the state with a regular job | The state is always correct and cannot be out of date | More calculation for the dashboard, checked by NFR-02 |
| AD-5 | Role and user ID come from request headers | Real login (SSO) | SSO is out of scope, and the role rules can still be tested | Not safe for real use, because a caller can send any role |

## 9. Team decisions

The first three interview rounds did not answer these points, so the team proposed a simple rule. The client representative confirmed TD-1 to TD-5 in round 4 and TD-8 in round 6. Round 7 qualified TD-4 and confirmed TD-6. Round 8 confirmed TD-7, TD-9 and TD-10.

| ID | Decision | Used in | Status |
|---|---|---|---|
| TD-1 | The first response is the first assignment, and its time starts at creation | REQ-08 | Assignment as first response confirmed (F8), start at creation is a team decision |
| TD-2 | The resolution time starts at the first classification | REQ-03 | Confirmed (F9) |
| TD-3 | A reopened ticket gets a new resolution deadline with the same priority | REQ-06 | Confirmed (F10) |
| TD-4 | A supervisor can also do the assignee's transitions and can close a resolved ticket without waiting for the owner if a reason is recorded | REQ-05 | Confirmed (F11, F26) |
| TD-5 | Only technicians and supervisors can open the dashboard | REQ-07 | Confirmed (F12) |
| TD-6 | Automatic closing happens at most 10 minutes after the window | REQ-11 | Confirmed (F23) |
| TD-7 | The thresholds of the non-functional requirements | NFR-01 to NFR-06 | Confirmed (F27) |
| TD-8 | A raised priority counts from the moment of the change and never moves the deadline later. A lowered priority counts from the first classification and never moves the deadline earlier. A passed deadline does not move | REQ-03 | Confirmed (F15, F16, F17) |
| TD-9 | Resolved and closed tickets are counted only by status. The dashboard list shows breached critical tickets first, then other breached tickets, then the remaining critical tickets | REQ-07 | Confirmed (F28) |
| TD-10 | A priority change before the first assignment changes the first response deadline, which always counts from the creation. After the first assignment and the first classification the result stays fixed | REQ-08 | Confirmed (F29) |

## 10. Differences from earlier documents

| Topic | Earlier | Now | Reason |
|---|---|---|---|
| Reopening window | 7 days (proposal §10, first version of issue #9) | 3 business days | Q6 |
| Assignment by a technician | To anyone (proposal §6, first version of issue #5) | Only to themselves | Q2 |
| Technicians and reassignment | Allowed (first version of issue #5) | Only supervisors | Q2 |
| Error codes | 400/403 and 400/409 (first versions of issues #8 and #9) | 400, 403, 404 and 409 with one meaning each | Needed for clear tests |
| Classifying a closed ticket | 400 (PR #11) | 409 | Same rule for all state errors |

Issues #5, #6, #8 and #9 already use the new rules. The decisions are recorded in the [change log](change-log.md). Issue #8 changes the classification of a closed ticket from 400 to 409 (CH-004).

## 11. Planned requirement changes

This rule remains outside the current scope. It will be handled in the [change log](change-log.md) with new acceptance criteria and tests. The escalation policy was also planned here and is now REQ-16 (CH-014).

| Topic | Description | Source |
|---|---|---|
| Automatic priority | Raise an unsolved classroom fault from `HIGH` to `CRITICAL` 30 minutes before the lecture | F6, EC-18 |
