# Final Report: IT Help Desk and Service Request Workflow

> The numbers in this report were taken on 27 December 2026 (`main` at `188bcd4`). The final test runs on H2 and PostgreSQL and the check of the CI package belong to v0.2.0. The line coverage and the non-functional checks were measured on earlier commits, which are named in 6.2 and 6.3.

| Item | Value |
|---|---|
| Topic | Topic 4, IT Help Desk and Service Request Workflow |
| Client | Simulated University IT Unit, role-played by Recep Göktuğ Avcı |
| Team | Cemil Koca, Okay Sezer, Recep Göktuğ Avcı |
| Method | Kanban with XP practices |
| Repository | https://github.com/ckaemm/it-helpdesk-workflow |
| Board | https://github.com/users/ckaemm/projects/1 |
| Final tag and commit | [v0.2.0](https://github.com/ckaemm/it-helpdesk-workflow/tree/v0.2.0), `6ed2e8b696197b277ad26fe6fe6d6bc5670535d5` |

## 1. Summary

The IT unit of a university gets its requests by e-mail, WhatsApp and phone. Requests get lost, and nobody knows who works on what. Our system stores each request as a ticket and controls its life from creation to closing.

The system covers the five core capabilities of the proposal: ticket creation, classification, assignment, status transitions with role rules, and deadlines with a dashboard. Overdue urgent tickets are escalated to the supervisor on the dashboard. All 16 system requirements are implemented. At the tagged release commit, 263 automated tests passed on each of H2 and PostgreSQL 16.16, and all 10 logged defects are recorded as verified. The recorded checks meet the non-functional targets under their stated conditions, with participant-reported evidence for setup time. These measurements span different revisions and are not all fresh measurements of v0.2.0 (see 6.3). The client representative accepted the actual v0.2.0 CI package on 27 December 2026.

The client and the interviews are simulated. No real IT staff were interviewed and no real university data was used.

## 2. Problem, client and scope

### 2.1 Stakeholders

| Stakeholder | Uses the system | Main interest |
|---|---|---|
| Requester (student or staff) | Yes | Report a problem easily, see its status, reopen it if it is not fixed |
| Technician | Yes | Clear list of work, one owner per ticket, fair time measurement |
| Supervisor (IT unit manager) | Yes | See overdue work and workload, assign critical tickets |
| Department or lab coordinator | No, affected non-user | Classrooms and labs work before the lecture starts |

### 2.2 Scope

| Included | Not included |
|---|---|
| Ticket creation, reading and history | Automatic machine diagnosis |
| Classification by category and priority | E-mail and SMS messages |
| Assignment to one technician | Login with university accounts |
| Status transitions, hold, limited reopening, automatic closing | Statistics per building, user satisfaction, monthly averages |
| Deadlines in working hours, first response target, dashboard | Automatic priority from the lecture timetable |
| Escalation of overdue urgent tickets on the dashboard | Holiday calendar |

## 3. Requirements

### 3.1 Elicitation

We used two techniques: a written interview with the client representative and an analysis of the current e-mail and spreadsheet work with synthetic records. The interview had nine rounds. Its results and the open conflicts are in [elicitation.md](elicitation.md).

One example of a conflict: the client first called a classroom fault High and later Critical. We asked again. The rule is now Critical if there is a lecture now or within 30 minutes, otherwise High.

Students from other teams checked the requirements of #5, #6, #8, #9, #10 and #30. For #5, #6, #9, #10 and #30 the record says that this was done before the code was written. For the escalation (#45) it was done one day after the code, by a person outside the team. This is a deviation from our proposal, and it is recorded in the [evidence index](evidence-index.md).

### 3.2 Specification

| Item | Number | Place |
|---|---:|---|
| User requirements | 8 | [SRS](srs.md) section 2 |
| System requirements | 16 | SRS section 3 |
| Measurable non-functional requirements | 6 | SRS section 4 |
| Decision tables | 3 | SRS section 5 |
| Form-based specifications | 2 | SRS section 6 |
| Detailed scenarios | 4 | SRS section 7 |
| UML diagrams | 5 | [uml-models.md](uml-models.md) |

The UML models are a use case diagram, a class diagram, two sequence diagrams (one shows a failure) and a state diagram. The [traceability matrix](traceability-matrix.md) links each requirement to its source, code and tests.

### 3.3 Requirement changes

The [change log](change-log.md) has 16 entries, including two proposed future-version requests (CH-015 and CH-016) that were not implemented in v0.2.0. These three show the full path from the request to the tests:

| Change | Why | Effect |
|---|---|---|
| CH-004: classifying a closed ticket returns 409, not 400 | All state conflicts should have the same error code | Changed a rule that was already implemented. The old test was replaced first (TDD-010), then the code |
| CH-011: when a priority is lowered, all hold times are calculated again with the new calendar | Defect DEF-006 showed that weekend hours were counted as working hours. The client decided the rule | New tests (TDD-015) and a new calculation from the saved hold intervals |
| CH-014: overdue High and Critical tickets are escalated once | The client wanted to see urgent tickets that nobody solved in time (Q8) | New requirement REQ-16, five test cycles (TDD-032 to TDD-036), a new job, a new field and a new dashboard column. The 247 older tests still passed |

For CH-014 the tests and the code were written from rules that the team proposed. The client accepted all six rules later on the same day, and nothing had to change.

## 4. Design

The application is one Spring Boot program with layers for the API, the use cases, the business rules and the data. PostgreSQL stores the data.

| Decision | Reason | Price |
|---|---|---|
| One application, not microservices | Three people and a short deadline | Parts cannot be deployed separately |
| Time comes from an injected `Clock` | Deadlines can be tested at the exact second | Every class that needs the time must get the clock |
| Version number on each ticket | Two people cannot overwrite each other's change | The second user must load the ticket again |
| The SLA state is calculated when a ticket is read | The response uses the current clock and stored ticket state | More work for the dashboard, checked with NFR-02 |
| Role and user ID come from request headers | A real login is out of scope | Not safe for real use, a caller can send any role |

### Main business rules

- **Permissions.** A technician can assign a ticket only to themselves. Only the assignee or a supervisor can work on it.
- **Resolution.** A ticket needs a resolution note of 15 to 2,000 characters.
- **Reopening.** Only the owner can reopen a resolved ticket, within 3 business days and at most 2 times.
- **Deadlines.** Critical tickets count all day and night. Other priorities count only in working hours. The time stops while a ticket is on hold.
- **Escalation.** A High or Critical ticket is escalated once when its deadline passes. A ticket on hold is escalated only if it was late before the hold. A reopening removes the escalation.
- **Simultaneous changes.** The second of two changes on the same version gets 409. The escalation also changes the version, so a user with an older version must load the ticket again.

## 5. Process

### 5.1 Kanban

The board has the columns Backlog, Ready, In Progress, Review and Done. In Progress and Review each have a limit of 2. We chose Kanban because three people do not need the roles and meetings of Scrum, and because the client's rules changed during the work. The rules are in [kanban-policies.md](kanban-policies.md).

The proposal planned a client meeting twice a week. The records show written client decisions, not regular meetings. The meetings were not held because the written answers were enough for the team to continue: the questions came in writing, mostly as messages and in some rounds as comments on GitHub, and the client representative (Göktuğ) answered them in writing in nine rounds. Nobody asked for a separate meeting after that, so the plan of two meetings a week was not followed.

### 5.2 Flow metrics

The numbers come from the status changes on the board. Cycle time goes from the first entry into In Progress to Done, without the time in Backlog or Ready.

| Week | Done | Mean cycle time | Median cycle time | Share of Review |
|---|---:|---:|---:|---:|
| 14 to 20 December | 8 | 9.1 h | 3.4 h | 94% |
| 21 to 27 December | 14 | 23.6 h | 18.9 h | 62% |
| Together | 22 | 18.4 h | 15.1 h | 68% |

- **WIP.** The highest number was 2 in In Progress and 2 in Review. The limits were never broken.
- **Longest item.** #8 (status transitions) took about 80 hours, almost all of it in Review. The review found two defects, and one of them needed a client decision.
- **Not counted.** #39 was closed because it was not needed, and #27 (this report) is still open.
- **Limits of the data.** The hours include nights and weekends, so they are not working hours. #24 went from In Progress directly to Done, and #25 was in Review only for a short time, so their review time is too low in this table. The card of #49 was made after its work was finished, so it shows only a few minutes.

The first week agrees with the snapshot of 20 December in the [evidence index](evidence-index.md). The numbers of every card and the script are in the [flow calculation](evidence/flow-final/flow-final.md).

### 5.3 Bottleneck and improvements

Review was the bottleneck in the recorded samples. Across the 19-PR baseline and four-PR follow-up in #26, 8 of 23 waited more than 12 hours for the first review; the longest was 27.8 hours. This sample ends at PR #46. Of the five later pull requests, #47, #48, #51 and #52 were reviewed in 6 minutes or less, and #50 waited 16.4 hours until the next day. The data does not show why they waited.

The team decided on two improvements on 25 December (EV-008 in the [evidence index](evidence-index.md)):

| Improvement | Before | After |
|---|---|---|
| CH-012: the author tells the group when a pull request is ready, and it is reviewed on the same day | 12 of 19 were reviewed on the same day | 3 of 4: #41 (8.1 h), #43 (15 min) and #44 (5 min). #46 waited 17.1 h and was reviewed on the next day |
| CH-013: every commit on `main` keeps its own CI run | 1 of 12 runs on `main` was cancelled | 0 of 8 runs were cancelled (22 to 25 December), but no two runs overlapped |

These figures agree with the #26 update merged in PR #47. Four follow-up pull requests are too few to establish an improvement, and #46 shows that the same-day rule was not always followed. The recorded CI sample did not contain the overlap that caused the original cancellation. These are dated samples, not claims about every later CI run.

Two further improvements came from defects found in review. Both lessons are recorded in the [defect log](defect-log.md) and were used again in a later feature, the escalation (REQ-16, PR #46):

| Improvement | Before | After |
|---|---|---|
| DEF-008: run the script of a page in a test and change the order of the answers | On 21 December all 183 tests passed on `da32be2`, but none ran the page script. The review of PR #23 found the defect by hand | `DashboardPageScriptTest` runs the script. Two of its three tests fail at `tdd-red-20` and all three pass at `f296270`. On 25 December the same test class was extended before the escalation was added to the page (`tdd-red-36`, then `5929072`) |
| DEF-010: test old tickets in every status when a new column is added | On 24 December all 237 tests passed on `30b2462`, but they used only new tickets. The upgrade check in the review of PR #34 found the missing deadline | Two upgrade tests fail at `tdd-red-29` and pass at `7e04a99`. For the new escalation column, tickets in all six statuses that a v0.1.0 ticket could reach were upgraded before the merge of PR #46 and again with the v0.2.0 CI image. All original fields and histories were kept |

The before and after results show that the new checks find these two defects, which the earlier test suites missed. Each lesson was used again in one later feature, so this does not show a long-term trend.

### 5.4 Reviews

All 28 pull requests merged through #52 have at least one APPROVED review by another member in GitHub. Twelve have at least one CHANGES_REQUESTED review. These counts describe review records, not an independent assessment of the substance of every review. Reviews found 9 of the 10 logged defects, before the code reached `main`.

### 5.5 Deviations from the plan

| Plan in the [proposal](proposal.md) | What we did | Effect |
|---|---|---|
| A client meeting twice a week | Nine rounds of written questions and answers, see 5.1 | The answers are recorded, but there were no regular live demonstrations |
| An independent review before the code of each core capability | Done after the code for the escalation (#45), see 3.1 | No rule had to change, but a problem would have been found late |
| Consulting the department or lab coordinator during elicitation | Only the supervisor role was interviewed, see [elicitation.md](elicitation.md) | The needs of the other roles come from the supervisor's answers |
| Pairing on the first items of each layer | The records do not show pairing sessions | Knowledge was shared through the pull request reviews |

Changes of the rules are not in this table. They are in the [change log](change-log.md).

## 6. Quality

### 6.1 Test-driven development

There are 36 recorded cycles in [tdd-evidence.md](tdd-evidence.md). A tag from `tdd-red-01` to `tdd-red-36` keeps each failing step.

| Member | Cycles | Example |
|---|---:|---|
| Cemil Koca | 10 | TDD-015: a hold over the weekend must not count as working time |
| Okay Sezer | 24 | TDD-022: the third reopening is rejected |
| Recep Göktuğ Avcı | 2 | TDD-030: a classification with an old version is rejected |

TDD-002 has a deviation from the normal order. It is described in the TDD document.

### 6.2 Test results

| Check | Result |
|---|---|
| Automated tests | 263 passed, 0 failures/errors/skips on H2 at release commit `6ed2e8b` |
| Tests on PostgreSQL 16 | 263 passed, 0 failures/errors/skips on PostgreSQL 16.16 at the same release commit `6ed2e8b` |
| Upgrade from v0.1.0 | Six old tickets in different statuses kept all original fields and complete histories when the actual v0.2.0 CI image replaced the old image on the same isolated database |
| Line coverage | 460 of 467 lines, 98.5% (`domain` 338/341, `service` 122/126), recorded in the PostgreSQL candidate run at `56e863f`; see [release validation](release-42-validation.md) |
| Acceptance scenarios | SC-1 to SC-4 are automated |
| Fault injection | 2 faults were added on purpose, and the tests found both |

Coverage counts the packages `domain` and `service`, because the business rules are there. Exact-release test summaries and CI-package checks are linked from [release validation](release-42-validation.md). This report update did not rerun the tests.

### 6.3 Non-functional requirements

| ID | Target | Result |
|---|---|---|
| NFR-01 | 95% of create and read requests in 500 ms, 20 users, 10,000 tickets | Met: 9.1 ms, no failed request in 5,937 |
| NFR-02 | 95% of dashboard requests in 1 second | Met: 54.5 ms |
| NFR-03 | 1,000 tickets survive a crash, health is UP in 60 seconds | Met: all tickets kept, 2.19 seconds |
| NFR-04 | All actions that are not allowed are rejected | Met: 272 of 272 combinations |
| NFR-05 | At least 80% line coverage | Met, see 6.2 |
| NFR-06 | A new person starts the system in 15 minutes | Reported as met: 6 min 17 s by Anıl Güler, who is not in the team. The terminal output was not kept, so the time is not checked independently |

NFR-01 and NFR-02 were measured on 22 December at `7f03b26`, on one laptop with PostgreSQL 17.6, with client, server and database colocated. The dashboard sample was 100 sequential requests; the create/read sample used 20 concurrent users for five minutes with a one-second pause after each request. These results do not establish production network latency or performance after all later changes. NFR-03 was measured at `47cdb44` on PostgreSQL 16.16; NFR-04 covers the defined transition/caller matrix, not every possible authorization request. NFR-06 was reported for `f7cc828`. See the [traceability matrix](traceability-matrix.md) for conditions and sources.

### 6.4 Defects

The [defect log](defect-log.md) has 10 defects, 9 major and 1 minor. All are verified. These three taught us the most:

| Defect | Cause | What we do now |
|---|---|---|
| DEF-005: lowering a priority could make a ticket overdue at once | The rule was checked with only one priority change | Test rules about changes with at least two changes, in both directions |
| DEF-008: a late answer replaced newer numbers on the dashboard | The page used every answer, and the tests did not run its script | Run the script in a test and change the order of the answers |
| DEF-010: tickets from before an upgrade had no first response deadline | The tests used only new tickets | Test old tickets in every status when a new column is added |

## 7. Delivery

The README explains how to use the system: the [quick start](../README.md#quick-start), the [deployment and rollback of a packaged image](../README.md#deploy-or-roll-back-a-packaged-image), the [API calls for the ticket lifecycle](../README.md#ticket-lifecycle) and the [dashboard](../README.md#dashboard).

### 7.1 Continuous integration

GitHub Actions runs `mvn clean verify` for each pull request and each push to `main`. A merge needs a green run and one approval.

Three runs failed on 18 December, all on the branch of PR #20. The failing tests for DEF-006 and DEF-007 were pushed before the fixes, so the red result was expected. The next run was green after the fixes, and `main` was not affected. The runs are listed in the [evidence index](evidence-index.md#failed-ci-runs) (EV-007).

### 7.2 Deployment and rollback

Each green run on `main` builds a Docker image with the version and the commit in its name. Release [v0.1.0](https://github.com/ckaemm/it-helpdesk-workflow/tree/v0.1.0) was made on 22 December 2026 from `745fe7f`. The image from CI was started with PostgreSQL 16 and passed the check.

We also practised a failed deployment. The new version got a wrong database address and did not start. The previous image was started again, and the existing ticket was still there. The steps are in the [evidence index](evidence-index.md).

The final release [v0.2.0](https://github.com/ckaemm/it-helpdesk-workflow/tree/v0.2.0) adds reopening (#9), first response (#30), classification version checks (#35) and escalation (#45). Its tag identifies `6ed2e8b696197b277ad26fe6fe6d6bc5670535d5`. [Main CI 52096437937](https://github.com/ckaemm/it-helpdesk-workflow/actions/runs/52096437937) passed. The downloaded CI image was tested without rebuilding: health, the ticket workflow, first response, escalation, version conflict/retry and preservation of six v0.1.0 records passed. Package identifiers, checksum, JSON evidence and limits are in [release validation](release-42-validation.md). PR #52 finalized acceptance documentation and closed #42. The release tag was not moved to the later documentation commit.

### 7.3 External software and licenses

The program uses open-source libraries. Most of them, for example Spring Boot, Tomcat and Jackson, have the Apache License 2.0. Hibernate has the LGPL 2.1, Logback the EPL 1.0 or LGPL, and the PostgreSQL driver the BSD 2-Clause license. A summary of the main dependencies with versions is in [dependencies.md](dependencies.md). All data in the tests and trials is synthetic.

## 8. Risks

| Risk from the proposal | What happened |
|---|---|
| R1 Scope grows | The deferred features stayed out. CH-005 records what was removed |
| R2 Not enough time | It did not stop the release. v0.2.0 was finished on 27 December with all 16 system requirements, and this report (#27) was the last open work |
| R3 Unclear transition and reopening rules | It happened. Independent reviews and client answers changed the rules (CH-008 to CH-011) |
| R4 Time rules are hard to test | Controlled using an injected clock and boundary tests; this does not eliminate all time-rule risk |
| R5 CI is broken or slow | Three expected red runs on a branch. One run on `main` was cancelled by the next push, and PR #28 changed the setting |
| R6 Different computers | It happened (DEF-003). The setup was fixed and checked on Windows |
| R7 Different Spring Boot experience | The risk register records no identified delay attributable to this risk; this does not establish that all members had equal experience |
| R8 Client not available | Client answers are recorded for all nine rounds |

## 9. Known limits

| Limit | Effect in practice |
|---|---|
| There is no real login. The program trusts the role in the request | Anyone who can reach the server can act as a supervisor. It must not be used with real data |
| Only the dashboard has a web page. All other actions use the REST API | A normal user would need a page or another program to create a ticket |
| Public holidays are not known | On a holiday the time still runs, so a ticket can be shown as overdue too early |
| The lecture timetable is not known | Staff must set a classroom fault to Critical by hand |
| A technician ID is checked only for its format | A ticket can be assigned to a wrong ID, and a supervisor has to correct it |
| An escalated ticket is shown on the dashboard, but nobody gets a message | The supervisor sees it only when the dashboard is open |
| The load check used one laptop | It does not show the speed in a real network |
| Reopening does not accept a reason (CH-015) | The technician has to ask the requester what is still wrong |
| Only the latest resolution note is kept (CH-016) | The next technician cannot see what was tried before |

The client accepted the last two limits for v0.2.0 and proposed them as changes for a future version.

## 10. What we learned

**Okay Sezer.** The hardest part was to reach people and get the work done, because everybody was busy. I called them again and again until the work was done. Next time I would meet with my teammates more often. We would agree on fixed hours and do the work together in these hours.

**Cemil Koca.** The main lesson from my work was to connect each result to its requirement, revision and environment. Passing tests on a development branch was not enough to establish that the released package worked. The most demanding cases in my work involved working-time calculations across holds and priority changes, and preserving old records during upgrades. DEF-006 also showed why an ambiguous rule needs a client decision before a fix can be judged correct. Next time I would clarify these cases earlier and keep package checks and their evidence together from the start.

**Recep Göktuğ Avcı.** The hardest part for me was to be the client and a team member at the same time. As the client I decided the rules, and as a team member I worked on a system that follows them. At the end I also accepted a release that contains my own change (#35). It was not always easy to keep these two roles apart. My main lesson comes from the process work in #26: a measurement must be defined before it is taken. I first compared review waiting times that did not have the same start and end point, so the numbers before and after the new rule could not be compared. Okay and Cemil found this in review, and I had to correct it in PR #41 and PR #43. Next time I would write down the start point, the end point and the time zone first, and collect the numbers after that.

## 11. Contributions

Snapshot through merged PR #52 on 27 December 2026: 28 merged PRs. Review counts are distinct merged PRs with a submitted non-author review by that member (including comments, changes requested or approval), not the number of review submissions. More than one member can review a PR. These numbers do not show the size or difficulty of the work.

| Member | Lead area | Merged pull requests | Pull requests reviewed | TDD cycles |
|---|---|---|---:|---:|
| Cemil Koca | CI, Docker, release | #7, #11, #14, #17, #20, #22, #28, #32, #33, #44, #50, #51, #52 | 10 | 10 |
| Okay Sezer | Requirements, UML, quality | #12, #15, #18, #19, #23, #29, #31, #34, #37, #46, #48 | 16 | 24 |
| Recep Göktuğ Avcı | Kanban flow, process, client role | #40, #41, #43, #47 | 3 | 2 |

**Okay Sezer.** I prepared the code and the tests with the help of AI, and I checked and approved the results. I followed the work in the team, reached my teammates and made sure that the work was finished.

**Cemil Koca.** My contributions covered ticket creation and classification, lifecycle rules and regression fixes, PostgreSQL setup, CI packaging, deployment and rollback evidence, and the v0.2.0 release. I reviewed assignment, SLA, dashboard, reopening, first-response and escalation work and followed the resulting corrections. For the final release, the exact commit passed 263 tests on both H2 and PostgreSQL, and the actual CI image preserved old records during upgrade. I coordinated these checks and the release documents, recorded the limits of Anıl’s setup report, and incorporated Göktuğ’s acceptance and future requests. Tool-executed checks and assistance are described below.

**Recep Göktuğ Avcı.** I played the client representative. I answered the team's questions in writing in all nine rounds, and the rules in the SRS come from these answers. I implemented REQ-15 (#35, PR #40): a classification with an old ticket version is rejected, with two TDD cycles (TDD-030 and TDD-031). I did the process work of #26 (PR #41, #43 and #47): the analysis of the three failed CI runs, the review waiting times before and after the same-day review rule, and the record of the two improvements. I reviewed PR #14, #37 and #48, and I requested changes on #37 before I approved it. On 27 December I tried the v0.2.0 CI package as the client and accepted it with two requests for a future version (section 13).

## 12. Use of AI and other assistance

**Okay Sezer.** I used Claude Code. Most of the code, tests, documents and review comments under my name were prepared with its help, and also the draft of this report. I gave the tasks, and I decided what to do and what to merge. I looked at the planned work before it started. I checked the results and gave my approval before they were sent to GitHub. I also had some suggestions changed. For example, I asked for a separate card for the document work (#49). I contacted my teammates for the client answers, the reviews and the approvals.

**Cemil Koca.** I used ChatGPT/Codex to help prepare code, tests, documents and review comments, and to run verification commands. Results were checked against tests, CI records and API/database outputs. I provided tasks and team clarifications and approved GitHub submissions. Corrections included the participant-reported setup time and the distinction between candidate checks and the actual CI package. Codex also helped edit this report.

**Recep Göktuğ Avcı.** I used Claude Code. Most of the code, tests, documents and review comments under my name were prepared with its help, and also my paragraphs in this report. This includes the REQ-15 change, the measurements and texts for #26, and my reviews. Claude Code also ran the client trial of v0.2.0: it downloaded the CI package, started it, sent the requests, opened the dashboard and wrote the acceptance comment. The two things I did not like (CH-015 and CH-016) were found in this trial. I gave the tasks, I read the results before they were sent to GitHub, and I made the decisions: the client answers, what to merge, and the acceptance of the release with the two requests.

## 13. Client check of the final version

Recep Göktuğ Avcı reported acceptance on 27 December 2026 after a session from 17:00 to 17:20 Europe/Istanbul (UTC+3). Claude Code ran the trial of v0.2.0 at `6ed2e8b696197b277ad26fe6fe6d6bc5670535d5`, using the actual CI package without rebuilding, on Windows 11 with PostgreSQL 16.16. His [source comment](https://github.com/ckaemm/it-helpdesk-workflow/issues/42#issuecomment-8122676211) records health, creation, classification, assignment, resolution, reopening, permissions, stale versions, history, first response and dashboard checks. The tool-executed trial backdated a synthetic deadline; Göktuğ evaluated the results and made the acceptance decision. The trial did not wait four hours for a natural escalation.

He accepted the release with two non-blocking future requests: allow a reopening reason (CH-015) and retain previous resolution notes (CH-016). Both remain proposed, not implemented. The trial did not repeat the old-database upgrade, expiry of the reopening window or automatic closure; the HIGH reopening deadline reset was inconclusive because the trial was on a Sunday. The 48-step transcript and three dashboard screenshots of the trial are in the [client trial files](evidence/release42/client-trial/README.md). The acceptance evidence is his comment, its linked [summary](release-42-validation.md#client-acceptance--27-december-2026) and these files. The use of Claude Code is described in section 12.
