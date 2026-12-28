# Evidence Index

Central index of process and delivery evidence for assessment.

**Tagged release (#42):** [v0.2.0](https://github.com/ckaemm/it-helpdesk-workflow/tree/v0.2.0) identifies `6ed2e8b696197b277ad26fe6fe6d6bc5670535d5`. [Release validation](release-42-validation.md#tagged-v020-package-verification--27-december-2026) records 263 passing tests on each database and the actual CI-package upgrade/workflow checks. [Göktuğ's client acceptance](release-42-validation.md#client-acceptance--27-december-2026) was reported on 27 December 2026 following a tool-executed trial and his human acceptance decision (see the [later disclosure](evidence/release42/client-trial-disclosure.md)); the [release notes](release-notes-0.2.0.md) record acceptance and two proposed future improvements.

## Process and delivery evidence

| ID | Date | Category | Description | Location / Link | Related items | Recorded by |
|---|---|---|---|---|---|---|
| EV-001 | 2026-12-16 | Code review | Okay Sezer requested CLOSED coverage, a TDD correction and a missing-header decision at `c927d27`. | [PR #11](https://github.com/ckaemm/it-helpdesk-workflow/pull/11) | #4, DEF-002 | Cemil Koca |
| EV-002 | 2026-12-16 | CI run | Successful PR build before review fixes. | [Run 49818543310](https://github.com/ckaemm/it-helpdesk-workflow/actions/runs/49818543310) | #11, `c927d27` | Cemil Koca |
| EV-003 | 2026-12-16 | Coverage report | Local verification at `96916e3` with 38 passing tests. JaCoCo line coverage for service 14/14, controller 29/29 and domain 72/74. | Run `mvn -B -ntp clean verify` at this revision and open `target/site/jacoco/index.html`. See [test evidence](tdd-evidence.md). | #4, #11, TDD-003 | Cemil Koca |
| EV-004 | 2026-12-16 | Demo | PostgreSQL 16 smoke checks on fresh volumes with the configuration in `8ea860d`. | [Verification steps](../README.md#verify) and results below | #13, DEF-003, REQ-01, REQ-04 | Cemil Koca |
| EV-005 | 2026-12-16 | Code review | Classification fixes approved after re-review | [Review and CI results](#review-and-ci-results) | #11, DEF-002, TDD-002, TDD-003 | Okay Sezer (review) |
| EV-006 | 2026-12-17 | Demo | Independent setup on Windows 11 | [Setup results](#independent-windows-setup) and [CI](#review-and-ci-results) | #13, #14, DEF-003 | Recep Göktuğ Avcı (verification) |
| EV-007 | 2026-12-24 | CI run | Causes of the failed CI runs of 18 December | [Failed CI runs](#failed-ci-runs) | #8, #20, #26, DEF-006, DEF-007 | Recep Göktuğ Avcı |
| EV-008 | 2026-12-25 | Flow review | Team decision on two process improvements | [Decision and results](#process-improvements-26) | #26, CH-012, CH-013 | Recep Göktuğ Avcı |
| EV-009 | 2026-12-25 | Demo | Independent setup reported by Anıl Güler: 6 min 17 sec. The terminal output was not kept. The result is based on the time that the participant reported. | [Setup report and limits](#independent-setup-for-nfr-06-38) | #38, NFR-06 | Anıl Güler (participant), Cemil Koca (record) |
| EV-010 | 2026-12-16 | Requirement review | Five UML models: use case, class, two sequence diagrams (one failure path) and ticket states | [UML models](uml-models.md) | #2 | Okay Sezer |
| EV-011 | 2026-12-17 to 2026-12-26 | Requirement review | Independent requirement reviews of #5, #6, #8, #9, #10, #30 and #45. The review of #45 was after the code | [Reviews](#client-and-requirement-reviews) and [review of #8](issue-8-independent-review.md) | CH-006 to CH-010, CH-014 | Okay Sezer, Cemil Koca |
| EV-012 | 2026-12-16 to 2026-12-25 | Client review | Nine rounds of written questions and decisions with the simulated client | [Elicitation](elicitation.md) | F1 to F35 | Okay Sezer, Cemil Koca |
| EV-013 | 2026-12-22 | Release | v0.1.0 with a versioned image from CI | [Releases](#releases) | #24, PR #28 | Cemil Koca |
| EV-014 | 2026-12-22 | Demo | Simulated failed deployment and rollback. The ticket was kept | [Rehearsal](#issue-24-packaging-rehearsal) | #24 | Cemil Koca |
| EV-015 | 2026-12-26 | Code review | Escalation checked on PostgreSQL 16 with 263 tests. An upgrade from v0.1.0 kept the old tickets | [Review of PR #46](https://github.com/ckaemm/it-helpdesk-workflow/pull/46#pullrequestreview-6514608659) | #45, REQ-16, CH-014 | Cemil Koca (review) |
| EV-016 | 2026-12-27 | Release | v0.2.0, the final release. The image from CI was checked and the client representative accepted it | [Release validation](release-42-validation.md), [release notes](release-notes-0.2.0.md) and [client trial files](evidence/release42/client-trial/README.md) | #42, PR #50 to PR #52 | Cemil Koca |
| EV-017 | 2026-12-28 | Flow review | Final flow numbers for 22 finished cards, calculated from the board history | [Flow calculation](evidence/flow-final/flow-final.md) | #27, PR #54 | Recep Göktuğ Avcı |

The [final report](final-report.md) summarizes the project. The requirements are in [srs.md](srs.md) and the diagrams in [uml-models.md](uml-models.md). Test and defect evidence is in [tdd-evidence.md](tdd-evidence.md), [defect-log.md](defect-log.md) and the [fault injection record](tdd-evidence.md#fault-injection-25). Risks are in [risk-register.md](risk-register.md).

**Categories:** `Board snapshot` · `CI run` · `Coverage report` · `Code review` · `Client review` · `Requirement review` · `Flow review` · `Release` · `Demo`

### EV-004 — Local and container startup

Before the fix, the database passed its health check but `docker compose port db 5432` returned `invalid IP:0`. After the fix, the mapping returned `127.0.0.1:5432` or `127.0.0.1:15432` with the override.

| Launch path | Host DB / HTTP ports | Application revision | Result |
|---|---|---|---|
| Host Maven, alternate ports | 15432 / 18080 | `414c5b1` | C1 passed |
| Compose, example environment | 5432 / 8080 | `414c5b1` | C1 passed |
| Host Maven, defaults | 5432 / 8080 | `41d55da` | C1 and C2 passed |
| Compose, example environment with port overrides | 15432 / 18080 | `41d55da` | C1 and C2 passed |

Each run returned UP (200), created a NEW ticket (201) and retrieved it (200). On both C2 runs, an absent role returned 403 and a technician PATCH returned 200. GET and a direct PostgreSQL query both confirmed ticket 1 held HARDWARE and HIGH. These were manual local checks, separate from the 38 passing Maven tests.

### Issue 8 local verification

On 18 December 2026 at `9019560`, `mvn -B -ntp clean verify` passed 140 tests on H2 and then 140 on an isolated PostgreSQL 16.14 cluster. Neither run had failures, errors or skipped tests. The PostgreSQL run used the Spring datasource overrides for URL, username, password and driver with a disposable test database. The test profile creates and drops tables. Never use a shared database for this check.

JaCoCo line coverage in the PostgreSQL run was 171/173 for domain, 47/47 for service and 39/39 for controller. Counts exclude DTOs, configuration and bootstrap code. [TDD-010 and TDD-011](tdd-evidence.md) cover CH-004 and T2. The later runs below cover the remaining #8 transitions.

- At `caf7538` all 163 tests passed on both databases. With the packaged JAR on loopback and a disposable PostgreSQL 16.14 database, two simultaneous HTTP resolutions returned 200 and 409. The synthetic ticket had five transitions before closure. The first manual assertion incorrectly counted classification as a transition. The repeated check verified the ordered states ASSIGNED, IN_PROGRESS, ON_HOLD, IN_PROGRESS and RESOLVED. After backdating only the synthetic resolution timestamp by seven days via SQL, the live scheduler added one SYSTEM closure after 58 seconds.
- At `6ecb70b` the suite also included a concurrent hold versus resolution test. Both databases passed all 164 tests with zero failures, errors or skips. PostgreSQL JaCoCo line counts were 237/239 in domain, 85/87 in service and 44/44 in controller, with the exclusions above. Automated tests invoke the job with a controlled Clock. The separate packaged run verified scheduling.
- The [TDD record](tdd-evidence.md) includes the three additional Red revisions. T9 and T10 use a seeded REOPENED state. Entry into that state remains #9.

**Assistance for #8.** An AI assistant translated the review and client reply, updated the specifications and drafted tests and Java changes. The changes were checked against the nine answers and exercised on both databases. The earlier 65-hour pause example was replaced by the client's two-hour rule in the requirements. The PostgreSQL integration test verifies two hours of pause credit and a 13:30 Istanbul deadline after resumption.

### Review and CI results

| Change | Approved revision and PR check | Merged revision and main check |
|---|---|---|
| #11 Classification | [Approval](https://github.com/ckaemm/it-helpdesk-workflow/pull/11#pullrequestreview-6377618387) · [`a108e70` passed](https://github.com/ckaemm/it-helpdesk-workflow/actions/runs/49870528396) | [`41d55da` passed](https://github.com/ckaemm/it-helpdesk-workflow/actions/runs/49871826558) |
| #14 Local PostgreSQL | [Approval](https://github.com/ckaemm/it-helpdesk-workflow/pull/14#pullrequestreview-6391507921) · [`875de3b` passed](https://github.com/ckaemm/it-helpdesk-workflow/actions/runs/49873569589) | [`ff33d7d` passed](https://github.com/ckaemm/it-helpdesk-workflow/actions/runs/50077166580) |

**EV-005.** Okay Sezer [requested changes](https://github.com/ckaemm/it-helpdesk-workflow/pull/11#pullrequestreview-6376102375) despite a passing build. The earlier tests missed the absent role header and did not cover closed tickets. The [TDD record](tdd-evidence.md) distinguishes the test-first fix for the missing header (403) from the retrospective regression test that checks a closed ticket stays unchanged. Okay confirmed both fixes and 38 passing tests. The proposed switch from 400 to 409 for closed tickets is tracked separately in [CH-004](change-log.md) and #8.

### Independent Windows setup

**EV-006.** On 2026-12-17, Recep Göktuğ Avcı [tested revision `875de3b`](https://github.com/ckaemm/it-helpdesk-workflow/pull/14#pullrequestreview-6391507921) on Windows 11 with Git Bash, Temurin 21.0.13, Maven 3.9.9 and Docker Compose 5.5.1. All 38 Maven tests passed. Another PostgreSQL instance occupied port 5432.

- **Host Maven.** With `DB_PORT=15432`, Compose published PostgreSQL at `127.0.0.1:15432`. Spring Boot connected successfully.
- **Full Compose.** On a fresh volume, both services became healthy. The application container used `db:5432` with the same host override.
- **Both paths.** Health returned UP. Ticket creation returned 201. Classification without a role returned 403 and technician classification returned 200. GET and SQL against the Compose database confirmed HARDWARE and HIGH.

The reviewer did not test the default host port, HTTP port overrides or reused volumes. The [review follow-up](https://github.com/ckaemm/it-helpdesk-workflow/pull/14#issuecomment-7809333081) led to a [PowerShell example](../README.md#run-locally) in #16. The Windows run used Git Bash. Application port binding remains unchanged.

### Failed CI runs

**EV-007.** Until 24 December 2026, three CI runs failed. All three belong to [PR #20](https://github.com/ckaemm/it-helpdesk-workflow/pull/20) (#8) and have the same background. Times are UTC.

| Run | Started | Revision | Failed tests | Cause |
|---|---|---|---:|---|
| [50355977001](https://github.com/ckaemm/it-helpdesk-workflow/actions/runs/50355977001) | 18 Dec 18:02:23 | `b443ad3` | 4 of 168 | Red tests for DEF-006 and DEF-007, no fix yet |
| [50356197145](https://github.com/ckaemm/it-helpdesk-workflow/actions/runs/50356197145) | 18 Dec 18:03:35 | `84209dd` | 2 of 168 | DEF-007 fixed in `039bd81`, DEF-006 still open |
| [50358929512](https://github.com/ckaemm/it-helpdesk-workflow/actions/runs/50358929512) | 18 Dec 18:18:19 | `9289a29` | 2 of 168 | main was merged into the branch, DEF-006 still open |
| [50675189737](https://github.com/ckaemm/it-helpdesk-workflow/actions/runs/50675189737) | 20 Dec 20:21:00 | `5e07638` | 0 of 168 | Green after the fix of DEF-006 in `6f87fac` |

- **Cause.** The build and the CI environment worked. Okay Sezer found two errors in the review of PR #20. Cemil Koca first pushed tests that show them (`tdd-red-15` and `tdd-red-16`), so CI had to fail. For DEF-006, `HoldPriorityRegressionTest` expected 22 December 06:30 UTC but got 31 December 14:30 UTC, because 65 normal hours on hold were added as working hours.
- **Fix.** DEF-007 was fixed on the same day. DEF-006 needed a client decision first. It was [given](https://github.com/ckaemm/it-helpdesk-workflow/issues/8#issuecomment-7860963534) on 19 December at 04:39 (CH-011), and `6f87fac` followed on 20 December at 20:20.
- **Duration.** The branch was red for about 50 hours: about 10.5 hours until the client decision and about 40 hours from the decision to the fix. The records do not show how much of this time was active work.
- **Effect.** main was not affected, because PR #20 was merged only after the green run.

### Independent setup for NFR-06 (#38)

**EV-009.** On 25 December 2026, Anıl Güler reported starting the system from a clean checkout of `f7cc82884f721036de173ec0356eb88f47cc9734`, using only that revision's README. Cemil relayed the participant's report and confirmed that Anıl had not previously examined, developed or run the project and had not contributed to the setup guide. Anıl ran the commands and resolved the port problem himself. AI assistance was used only afterwards to prepare the report, not for setup guidance or execution.

| Measurement or condition | Reported result |
|---|---|
| Date and timezone | 2026-12-25, UTC+03:00 (Türkiye) |
| Computer | Monster ABRA A7 V14.3, Intel Core i7-12700H, 32 GB RAM |
| Operating system and shell | Windows 11 Home (10.0.26300), PowerShell 7.7.0 |
| Docker / Compose | Docker 29.10.2 / Compose v5.8.1; installed and running before timing |
| Initial project state | New clone in a separate directory; participant reported zero Docker images, containers and volumes |
| Start | 12:01:01 |
| First `/health` UP and end | 12:07:18 |
| Total | 6 min 17 sec (377 sec), including downloads, dependency installation, build, port troubleshooting and readiness waits; no interruption |
| Target | At most 15 minutes; reported duration is 8 min 43 sec below the threshold |
| Health command | `curl http://localhost:8080/health` |
| Health response | `{"status":"UP","service":"it-helpdesk"}` |

**Correction history.** The initial report said 12:01:00–12:04:17 and 3 min 17 sec. Cemil corrected the duration to 6 min 17 sec as a reporting typo and then explicitly supplied 12:01:01–12:07:18. Those corrected timestamps differ by exactly 377 seconds. The initial answer to the negatively worded prior-familiarity question was also corrected: Cemil confirmed no prior project involvement and no setup-guide contribution. No timestamps were inferred from the duration.

**Port problem.** `docker compose up --build --wait` initially failed to bind host port 5432 with the reported Windows message `An attempt was made to access a socket in a way forbidden by its access permissions.` The participant found the PowerShell override in the README's Run locally section, set `$env:DB_PORT = "15432"` and reran the Compose command successfully. The error establishes a bind failure, not its underlying cause.

**README improvements in #38.** The Compose section now includes the alternative host-port instructions and a startup troubleshooting section. The optional `.env` copy has a PowerShell example that preserves existing files. Prerequisites describe the required Compose command capabilities and link the reported version instead of implying only major version 2 can be used. Startup guidance also reminds readers to start the Docker daemon and allow for first-build downloads. The participant tested the original revision above, not these later documentation changes.

**Additional checks reported after timing.** Using synthetic data, the participant reported ticket creation (201, NEW), retrieval (200), classification (HARDWARE/HIGH), assignment (ASSIGNED), start (IN_PROGRESS), hold (ON_HOLD), resume (IN_PROGRESS), resolve (RESOLVED), requester close (CLOSED), history retrieval (200, six entries) and the supervisor dashboard (200). These checks were outside the measured interval. The complete Maven test suite was not run by the participant. No reopening check was reported.

**Evidence and limitations.** The terminal output was not kept. The result is based on the time that the participant reported. Although the initial report named `NFR06-terminal.txt`, no terminal file will be supplied; no screenshots were supplied either. Environment versions and outcomes above are participant-reported, not independently checked against raw output. The reported duration meets the NFR-06 threshold, with this evidence limitation retained. Okay reviewed the timing and documentation at `f453d76`; his review does not independently verify the participant's execution. Do not substitute an AI-run setup for this participant's attempt.

**Assistance for #38.** AI helped the participant format the report after the manual attempt, as clarified by Cemil. An AI assistant then translated the supplied report into this record, updated the traceability entry and drafted the README changes. Verification compared the port guidance with `docker-compose.yml`, checked the corrected timestamp arithmetic and distinguished reported results from uninspected terminal evidence. Substantial corrections include the duration and timestamps, the prior-familiarity answer, the reporting-only scope of AI help and avoiding an unsupported diagnosis of the Windows port error. Local checks of the documentation changes are reported separately from the participant's measurement.

**Documentation-change verification (Cemil's workspace).** `git diff --check` passed. Rendering `docker compose config --format json` with `DB_PORT=15432` confirmed host port 15432 and app-to-database port 5432, without starting containers. `mvn -B -ntp clean verify` passed all 247 tests on H2 after rerunning outside the sandbox; the first attempt failed during Mockito initialization (98 errors, no assertion failures). That environment failure is not TDD evidence. PowerShell was unavailable locally. [Okay's review](https://github.com/ckaemm/it-helpdesk-workflow/pull/44#pullrequestreview-6506273123) reports checking the copy command on Windows PowerShell 5.1: it creates a missing `.env` and preserves an existing one. These checks do not independently verify Anıl's reported execution or claim that he ran Maven.

### Assistance record for #16

An AI assistant drafted the evidence summaries and shell instructions and checked them against GitHub reviews, workflow runs and Compose configuration. The setup record distinguishes the tested Git Bash commands from the added PowerShell example.

## Flow metrics

### Week of 14–20 December 2026

Snapshot taken on Sunday 20 December at 23:27:54 Istanbul time (20:27:54 UTC). The reporting week starts on Monday in Istanbul and was still open at the cutoff. All 11 issue cards on the [Kanban board](https://github.com/users/ckaemm/projects/1) were included. The first recorded status entry was on 15 December. The figures below use board transitions from the linked issue timelines and the definitions in [Kanban policies, section 5](kanban-policies.md#5-flow-metrics).

| Metric | Observed through the cutoff |
|---|---|
| Throughput | 8 issues entered Done. Four on 16 December, three on 17 December and one on 18 December. |
| Mean cycle time | 0.380 calendar days (9 h 07 min), across the eight Done items. |
| Current WIP | In Progress 0/2, Review 1/2 (#8). The other columns contained 2 Backlog, 0 Ready and 8 Done. |
| Peak WIP and breaches | In Progress peaked at 2 and Review at 2. Replaying the recorded status changes showed zero breaches of either limit. |
| Maximum age of current WIP | #8 was the only started, unfinished item. It entered In Progress on 18 December at 08:27:45 UTC. At the cutoff it was 2.500 calendar days old, including 2 days 11 h 29 min in Review. |

**Completed-item evidence.** Times below are UTC in December 2026. Cycle time sums elapsed time in In Progress and Review, excluding any return to Backlog or Ready. Review time is part of cycle time. Durations are hours:minutes:seconds.

| Issue history | First In Progress | Done | Cycle time | Time in Review |
|---|---|---|---:|---:|
| [#1](https://github.com/ckaemm/it-helpdesk-workflow/issues/1) | 16 Dec 17:07:37 | 16 Dec 18:44:23 | 1:36:46 | 1:36:38 |
| [#2](https://github.com/ckaemm/it-helpdesk-workflow/issues/2) | 16 Dec 17:07:49 | 16 Dec 18:58:05 | 1:50:16 | 0:09:29 |
| [#3](https://github.com/ckaemm/it-helpdesk-workflow/issues/3) | 15 Dec 19:57:45 | 16 Dec 09:45:59 | 13:48:14 | 13:43:14 |
| [#4](https://github.com/ckaemm/it-helpdesk-workflow/issues/4) | 16 Dec 14:17:39 | 16 Dec 18:27:21 | 4:09:42 | 4:05:36 |
| [#5](https://github.com/ckaemm/it-helpdesk-workflow/issues/5) | 17 Dec 12:43:10 | 17 Dec 15:20:36 | 2:37:26 | 0:36:45 |
| [#6](https://github.com/ckaemm/it-helpdesk-workflow/issues/6) | 17 Dec 12:43:11 | 17 Dec 18:33:38 | 1:08:18 | 0:54:44 |
| [#13](https://github.com/ckaemm/it-helpdesk-workflow/issues/13) | 16 Dec 18:24:51 | 17 Dec 14:35:14 | 20:10:23 | 19:59:45 |
| [#16](https://github.com/ckaemm/it-helpdesk-workflow/issues/16) | 17 Dec 14:40:30 | 18 Dec 18:18:18 | 27:37:48 | 27:35:45 |

**Interpretation and limits.** #6 spent 5:50:27 between its first start and Done. Its return to Backlog and Ready accounts for the 4:42:09 excluded above. The #5 timeline also has inconsistent prior-state labels between Ready and Backlog before work started. Those entries do not affect its measured cycle. The figures measure recorded board occupancy. They cannot establish hands-on effort, the cause of each wait, or when a card should have moved.

Review accounted for nearly all the recorded cycle time on #13 and #16. [#8](https://github.com/ckaemm/it-helpdesk-workflow/issues/8) also stayed in Review while the team clarified a rule, fixed two findings and requested another review on [PR #20](https://github.com/ckaemm/it-helpdesk-workflow/pull/20). This makes Review worth discussing. The history alone cannot establish reviewer availability as the cause. A team conclusion, agreed action and follow-up measurement are still pending. Update of 25 December: see the [team decision](#process-improvements-26).

**Assistance.** An AI assistant extracted GitHub Projects status-change events, calculated the durations, replayed WIP and drafted this entry. It checked the resulting column totals against the 11 current board cards and the eight Done items against closed issues and merged PRs. The #6 calculation excludes its recorded return to the queue.

### Measurements before the process changes (#26)

Measured on 24 December 2026 from the GitHub data of pull requests and CI runs.

**Waiting time for the first review.** Corrected on 25 December 2026 after Cemil's comment, so that before and after use the same start and end. All 19 merged PRs from #7 to #40 are counted.

- **Start.** The moment the PR was ready for review. For a PR opened as a draft this is the "ready for review" event on GitHub. For all other PRs it is the opening of the PR.
- **End.** The moment the first review by another team member was submitted on GitHub.
- **Same day.** Start and end are on the same calendar date in Istanbul time (UTC+3).
- Nights are included. Four of the 19 PRs were opened as drafts (#22, #28, #32, #33). #22, #28 and #32 were marked as ready 2 to 4 minutes after opening. #33 was reviewed while it was still a draft, so its waiting time is 0. The first version of this table counted from the opening of the PR. With the new start the three numbers below stay the same.

| Measure | Value |
|---|---|
| PRs that waited more than 12 hours | 7 of 19 (#7, #14, #17, #22, #28, #31, #34) |
| Median | 2.6 hours |
| Longest | 27.8 hours (#34) |
| Reviewed on the same day (Istanbul time) | 12 of 19 |

The 7 PRs that were not reviewed on the same day are the same 7 that waited more than 12 hours. Five of them were ready between 20:46 and 23:35 Istanbul time. #17 was ready at 17:42 and #34 at 12:32. The numbers do not show why a PR waited.

**CI runs on main.** Before PR #28, all pushes to main shared one concurrency group, so a new push could cancel the run of the commit before it. This happened to [`c786893`](https://github.com/ckaemm/it-helpdesk-workflow/actions/runs/50839701197) on 21 December, when PR #20 and PR #22 were merged 9 seconds apart. Since `38e6f05` (PR #28) every commit on main has its own group.

| Period | Runs on main | Cancelled |
|---|---:|---:|
| Before PR #28 (15 to 21 December) | 12 | 1 |
| From PR #28 (22 to 24 December) | 8 | 0 |

This is little data. Since the change, no run on main started before the previous one had finished. So the situation that caused the problem has not happened again, and these runs do not prove that the change works.

### Process improvements (#26)

**EV-008.** Decision of 25 December 2026. Participants: Okay Sezer, Cemil Koca and Recep Göktuğ Avcı. There was no meeting. The decision was made in writing, in these steps. Times are UTC.

- **Proposal.** Okay proposed both improvements in the team's group chat. The chat is not stored in the repository. Göktuğ [wrote the proposal down in #26](https://github.com/ckaemm/it-helpdesk-workflow/issues/26#issuecomment-8037246209) on 24 December at 15:05 and agreed in the same comment. Okay [confirmed in his review of PR #41](https://github.com/ckaemm/it-helpdesk-workflow/pull/41#pullrequestreview-6505903276) that the decision is written as he proposed it.
- **Cemil's agreement.** Cemil [agreed in #26](https://github.com/ckaemm/it-helpdesk-workflow/issues/26#issuecomment-8060436492) on 25 December at 08:01 (11:01 in Istanbul). His agreement came in #26, not in the group chat.
- **Correction.** Göktuğ committed this record in `b829db0` on 25 December at 00:15 (03:15 in Istanbul), about eight hours before Cemil's written answer. That first version said that all three agreed in a group chat. This was wrong for Cemil and was corrected after the reviews of Okay and Cemil. The decision was complete with Cemil's answer.

| Improvement | Before | Action | After |
|---|---|---|---|
| Reviews without waiting (CH-012) | 7 of 19 PRs waited more than 12 hours for the first review, median 2.6 hours. 12 of 19 were reviewed on the same day (Istanbul time) | The author tells the group when a PR is ready. The reviewer looks at it on the same day. A review comes before new work. | 4 PRs (#41, #43, #44, #46): 1 of 4 waited more than 12 hours, median 4.2 hours. 3 of 4 were reviewed on the same day (Istanbul time). [PR #46](https://github.com/ckaemm/it-helpdesk-workflow/pull/46) waited 17 hours 8 minutes and was reviewed on the next day, so the rule was not followed for it. Four PRs do not show an improvement. |
| Every commit on main keeps its own CI run (CH-013) | 1 of 12 runs on main was cancelled | Own concurrency group for every commit on main (`38e6f05`, PR #28) | 0 of 8 runs were cancelled (22 to 25 December). No two runs overlapped, so the change is not tested in the situation that caused the problem. |

- **Reviews.** PR #37 and PR #40 got their first review in less than 15 minutes on 24 December. This was before the decision, so they count as before and do not show an effect of the new rule. [PR #41](https://github.com/ckaemm/it-helpdesk-workflow/pull/41) is the first PR under the rule. It was marked as ready for review on 25 December at 03:16:14 Istanbul time (00:16:14 UTC) and Okay Sezer [submitted the first review](https://github.com/ckaemm/it-helpdesk-workflow/pull/41#pullrequestreview-6505903276) at 11:24:49 Istanbul time (08:24:49 UTC). That is 8:08:35, and both moments are on 25 December in Istanbul time. The time includes the night. The PR was marked as ready before Cemil's written agreement, and the review came 23 minutes after it. This is a single PR, so it does not show that the rule works. Before and after now use the same start and end, see [the definition](#measurements-before-the-process-changes-26). Counted from its opening as a draft on 24 December at 18:05 Istanbul time, PR #41 waited 17.3 hours. That time is not used, because the PR was a draft until the decision could be recorded.
- **Reviews after the rule, final numbers.** Measured on 26 December 2026 from the GitHub data, with the same start and end as before. Three more PRs were merged after PR #41. None of them was opened as a draft, so the start is the opening of the PR. Times are Istanbul time.

  | PR | Ready for review | First review by another team member | Waiting time | Same day |
  |---|---|---|---:|---|
  | [#41](https://github.com/ckaemm/it-helpdesk-workflow/pull/41) | 25 Dec 03:16 | [25 Dec 11:24](https://github.com/ckaemm/it-helpdesk-workflow/pull/41#pullrequestreview-6505903276), Okay Sezer | 8 h 9 min | Yes |
  | [#43](https://github.com/ckaemm/it-helpdesk-workflow/pull/43) | 25 Dec 12:13 | [25 Dec 12:28](https://github.com/ckaemm/it-helpdesk-workflow/pull/43#pullrequestreview-6506314470), Okay Sezer | 15 min | Yes |
  | [#44](https://github.com/ckaemm/it-helpdesk-workflow/pull/44) | 25 Dec 12:17 | [25 Dec 12:21](https://github.com/ckaemm/it-helpdesk-workflow/pull/44#pullrequestreview-6506273123), Okay Sezer | 5 min | Yes |
  | [#46](https://github.com/ckaemm/it-helpdesk-workflow/pull/46) | 25 Dec 21:57 | [26 Dec 15:05](https://github.com/ckaemm/it-helpdesk-workflow/pull/46#pullrequestreview-6514266768), Cemil Koca | 17 h 8 min | **No** |

  PR #46 did not follow the same-day rule. It was opened at 21:57 and the first review came on the next day at 15:05, after 17 hours 8 minutes. This is the same pattern as before the rule, when five of the seven late PRs were ready between 20:46 and 23:35. The rule did not change what happens to a PR that is ready late in the evening. The data does not show why PR #46 waited.

  | Measure | Before (19 PRs) | After (4 PRs) |
  |---|---|---|
  | PRs that waited more than 12 hours | 7 of 19 | 1 of 4 (#46) |
  | Median | 2.6 hours | 4.2 hours |
  | Longest | 27.8 hours (#34) | 17.1 hours (#46) |
  | Reviewed on the same day (Istanbul time) | 12 of 19 | 3 of 4 |

  The median after the rule is higher than before, and the share of late PRs is about the same (1 of 4 against 7 of 19). With four PRs these numbers can change with a single PR, so they show no improvement and also no clear worsening.
- **CI.** The change was made on 22 December, before this decision. The team decided to keep it as a rule. Checked again on 25 December at 08:33 UTC in the [runs on main](https://github.com/ckaemm/it-helpdesk-workflow/actions/workflows/ci.yml?query=branch%3Amain): still 8 runs since PR #28, none cancelled, and no new run since 24 December. The closest pair was [51608967316](https://github.com/ckaemm/it-helpdesk-workflow/actions/runs/51608967316), which ended at 14:55:11 on 24 December, and [51609819445](https://github.com/ckaemm/it-helpdesk-workflow/actions/runs/51609819445), which started at 14:58:48. No run started while another was still running, so the cancel problem has not been checked under that condition. We will not make extra merges only to produce this evidence.
- **Conclusion.** We cannot say yet that either change made the process better. The review rule has four PRs after the decision. Three were reviewed on the same day and one, PR #46, was not, so the rule was broken once in four PRs and the numbers are not better than before. The CI change has not met two overlapping runs. Only a few items are left in the project, so the comparison stays small.

## Client and requirement reviews

| Date | Type (client / independent requirement review) | Participants | Items reviewed | Outcome | Change-log refs |
|---|---|---|---|---|---|
| 2026-12-17 | Independent requirement review | Student from another team (name not published), Okay Sezer | #5 (REQ-02) | Before any code was written. The rules were clear in general, with three open points: (1) the result for an invalid technician ID, (2) whether simultaneous assignment is checked in a unit or an integration test, (3) the result for a missing `X-User-Id`. All three are now answered in the SRS and in #5 | CH-006 |
| 2026-12-17 | Independent requirement review | Student from another team (name not published), Okay Sezer | #6 (REQ-03, REQ-09, REQ-12) | Before any code was written. The reviewer checked all example dates and found them correct. Three open points: (1) whether the 30 minutes of the at risk rule are working minutes, (2) a ticket raised from High to Critical could be overdue at once, (3) whether public holidays are skipped. (1) and (3) are now written clearly, (2) changed the rule | CH-007 |
| 2026-12-17 | Client review (written) | Recep Göktuğ Avcı (client representative, role-played), Okay Sezer | Priority change rules (REQ-03) | All three rules accepted, see [elicitation](elicitation.md) round 6 (F15 to F17) | CH-007 |
| 2026-12-17 (recorded) | Independent requirement review | Anonymous Computer Engineering student from another project team, Cemil Koca | #8 (DT-1, REQ-05, REQ-10, REQ-11 and related rules) | [12 responses and nine client questions](issue-8-independent-review.md). The worked example shows a 63-hour difference in pause credit. See the client response below. | CH-008 to CH-010 |
| 2026-12-18 | Written client decision | Recep Göktuğ Avcı (simulated client), Cemil Koca | #8 and shared rules for #9 and #10 | [Original reply](https://github.com/ckaemm/it-helpdesk-workflow/issues/8#issuecomment-7828175474) and [English record F18–F26](elicitation.md#27-round-7) cover all nine questions. | CH-008 to CH-010 |
| 2026-12-21 | Independent requirement review | Student from another team (name not published), Okay Sezer | #10 (REQ-07) | Before any code was written. The reviewer found the updated rules, the order of the list and the numbers for tickets on hold clear. One open point: whether critical or breached tickets on hold are in the list. They are, and REQ-07 says it now. Suggested for a later version: tickets resolved per week and repeated faults per building (outside the first version, CH-005) | TD-9 |
| 2026-12-22 | Independent requirement review | Student from another team (name not published), Okay Sezer | #9 (REQ-06) | Before any code was written. The reviewer found the rule and the example dates clear. Questions about the exact end of the window, the assignee and status after reopening, and automatic closing are already answered in REQ-06, FS-2 and REQ-11. If the priority is lowered after a reopening, the time counts from the reopening, and the deadline never moves earlier. REQ-06 says it now. The reviewer also proposed to require a reason for reopening. This would change the approved rule and needs a client decision, so it is not part of #9. It is kept as an idea for a later version | None |
| 2026-12-22 | Independent requirement review | Student from another team (name not published), Okay Sezer | #30 (REQ-08) | Before any code was written. The reviewer found the rule clear. Two cases should be written down: (1) a ticket created outside working hours, (2) a ticket that gets its priority after the target time has already passed. The reviewer agreed that a new priority before the first assignment changes the deadline, and that the result stays fixed after it. REQ-08 says all of this now | TD-10 |
| 2026-12-24 | Written client decision | Recep Göktuğ Avcı (simulated client), Okay Sezer | TD-7 (NFR targets), TD-9 (REQ-07), TD-10 (REQ-08) | All three confirmed as written, see [elicitation](elicitation.md#28-round-8) (F27 to F29). The client noted that the setup time for NFR-06 is not recorded yet | No change |
| 2026-12-25 | Written client decision | Recep Göktuğ Avcı (simulated client), Okay Sezer | Escalation rules (REQ-16) | All six proposed rules accepted, see [elicitation](elicitation.md#29-round-9) (F30 to F35). The code was written before the answer and did not have to change | CH-014 |
| 2026-12-26 | Independent requirement review | Person outside the team (name not published), Okay Sezer | #45 (REQ-16) | **After the code was written**, and the reviewer was told so. The reviewer got the rules as a short written text with three questions. The rules were clear, no missing case was found and no rule was seen as wrong or unfair. No change was requested | None |

**Deviation for REQ-16 (#45).** The proposal asks for an independent requirement review before the implementation of a core capability. For REQ-16 this review was not done before the code was written on 25 December 2026. The client decision of the same day and the review of PR #46 do not replace it. The review was done on 26 December 2026, after the implementation (see the last row of the table).

### Issue #24 packaging rehearsal

Before the dashboard merge, the local preview used application source at `fa21c66`, the Dockerfile and the release Compose override from the #24 branch. Maven passed all 168 tests. Docker built `it-helpdesk:issue24-preview`. In an isolated Compose project, the image started with PostgreSQL 16, the health endpoint returned `UP`, and the API created and retrieved synthetic ticket 1 (“Preview printer”, status `NEW`). The temporary project and its test volume were removed after verification. At this first rehearsal the hosted package, tagged release and rollback exercise were pending.

An AI assistant drafted the CI packaging step, Compose override and deployment instructions and verified the local build, startup and API checks.

**Simulated failed deployment and rollback, 22 December 2026.** The rehearsal used a dedicated Compose project and a single PostgreSQL 16 volume throughout. The previous local preview image was built from application revision `fa21c66`. The new local image was `it-helpdesk:0.1.0-1c4f7a7085ce0ce09f2ca7ad75c5fc314082fe98`. Full Maven verification at that revision passed 186 tests with zero failures, errors or skips.

1. Started the previous preview and created ticket 1, “Rollback rehearsal”, status NEW. Health reported UP.
2. Deployed the candidate on the same database. Health reported UP. Ticket 1 retained its title and status, the supervisor summary counted one NEW ticket and the root page served the dashboard.
3. Simulated a bad deployment by overriding the candidate datasource URL to use port 1 on the database container. The app exited with code 1 and Compose failed its deployment check.
4. Removed the override and restored the previous preview. The running container reported image `it-helpdesk:issue24-preview`, health returned UP and ticket 1 retained its title and status. The isolated project and volume were removed after verification.

An AI assistant prepared the release notes, ran the exercise and checked the HTTP responses and restored image.

### v0.1.0 release notes

This first increment lets a requester create a ticket and staff classify, assign and track it through resolution and closure. The service dashboard summarizes open work and highlights breached or critical tickets.

| Included work | Issues |
|---|---|
| Ticket creation, classification and assignment | #3, #4, #5 |
| SLA deadlines, status transitions, holds and closure | #6, #8 |
| Dashboard summary and web page | #10 |
| PostgreSQL setup and independent setup evidence | #13, #16 |
| Requirements baseline and Kanban measurements | #1, #2, #21 |
| Versioned image and deployment instructions | #24 ([merged PR #28](https://github.com/ckaemm/it-helpdesk-workflow/pull/28)) |

Ticket reopening (#9) and first-response tracking (REQ-08) are not part of v0.1.0. They were merged later with PR #31 and PR #34. The [dashboard integration CI](https://github.com/ckaemm/it-helpdesk-workflow/actions/runs/50875999356) covers the earlier application baseline.

## Releases

| Version / Tag | Date | Commit | Included items | CI run | Notes |
|---|---|---|---|---|---|
| [v0.1.0](https://github.com/ckaemm/it-helpdesk-workflow/tree/v0.1.0) | 2026-12-22 | [745fe7f](https://github.com/ckaemm/it-helpdesk-workflow/commit/745fe7fb526cb86d107cf253aefa200b21c8a3a8) | [Included issues](#v010-release-notes) | [Successful main CI](https://github.com/ckaemm/it-helpdesk-workflow/actions/runs/51093018882) | Downloaded CI image passed the PostgreSQL deployment check. |
| [v0.2.0](https://github.com/ckaemm/it-helpdesk-workflow/tree/v0.2.0) | 2026-12-27 | [6ed2e8b](https://github.com/ckaemm/it-helpdesk-workflow/commit/6ed2e8b696197b277ad26fe6fe6d6bc5670535d5) | [Release notes](release-notes-0.2.0.md) | [Successful main CI](https://github.com/ckaemm/it-helpdesk-workflow/actions/runs/52096437937) | Downloaded CI image verified on PostgreSQL 16.16; [client accepted on 27 December](release-42-validation.md#client-acceptance--27-december-2026), with two non-blocking future-version requests. |

**Release image verification (#24).** The packaging step follows successful Maven verification in the [tagged workflow](https://github.com/ckaemm/it-helpdesk-workflow/blob/v0.1.0/.github/workflows/ci.yml). The [CI archive](https://github.com/ckaemm/it-helpdesk-workflow/actions/runs/51093018882/artifacts/17560138920) was downloaded and loaded with Docker. Its image tag was `it-helpdesk:0.1.0-745fe7fb526cb86d107cf253aefa200b21c8a3a8`. Its revision label matched the Git tag’s target. The linux/amd64 image ran on an Apple M5 arm64 Docker host with PostgreSQL 16.16 in an isolated Compose project. Health returned UP. The API created synthetic ticket 1 (“Release 010”) and returned the same ID, title and NEW status on retrieval. The supervisor dashboard counted one NEW ticket.

The [rollback rehearsal](#issue-24-packaging-rehearsal) records recovery of an existing ticket across two images. The [tagged deployment instructions](https://github.com/ckaemm/it-helpdesk-workflow/blob/v0.1.0/README.md#deploy-or-roll-back-a-packaged-image) explain volume retention and schema compatibility. An AI assistant performed the image checks and reconciled this entry with the remote tag, main CI run and artifact inventory.
