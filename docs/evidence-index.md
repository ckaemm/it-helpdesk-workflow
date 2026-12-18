# Evidence Index

Central index of process and delivery evidence for assessment.

## Process and delivery evidence

| ID | Date | Category | Description | Location / Link | Related items | Recorded by |
|---|---|---|---|---|---|---|
| EV-001 | 2026-12-16 | Code review | Okay Sezer requested CLOSED coverage, a TDD correction and a missing-header decision at `c927d27`. | [PR #11](https://github.com/ckaemm/it-helpdesk-workflow/pull/11) | #4, DEF-002 | Cemil Koca |
| EV-002 | 2026-12-16 | CI run | Successful PR build before review fixes. | [Run 49818543310](https://github.com/ckaemm/it-helpdesk-workflow/actions/runs/49818543310) | #11, `c927d27` | Cemil Koca |
| EV-003 | 2026-12-16 | Coverage report | Local verification at `96916e3` with 38 passing tests. JaCoCo line coverage for service 14/14, controller 29/29 and domain 72/74. | Run `mvn -B -ntp clean verify` at this revision and open `target/site/jacoco/index.html`. See [test evidence](tdd-evidence.md). | #4, #11, TDD-003 | Cemil Koca |
| EV-004 | 2026-12-16 | Demo | PostgreSQL 16 smoke checks on fresh volumes with the configuration in `8ea860d`. | [Verification steps](../README.md#verify) and results below | #13, DEF-003, REQ-01, REQ-04 | Cemil Koca |
| EV-005 | 2026-12-16 | Code review | Classification fixes approved after re-review | [Review and CI results](#review-and-ci-results) | #11, DEF-002, TDD-002, TDD-003 | Okay Sezer (review) |
| EV-006 | 2026-12-17 | Demo | Independent setup on Windows 11 | [Setup results](#independent-windows-setup) and [CI](#review-and-ci-results) | #13, #14, DEF-003 | Recep Göktuğ Avcı (verification) |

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

### Assistance record for #16

An AI assistant drafted the evidence summaries and shell instructions and checked them against GitHub reviews, workflow runs and Compose configuration. The setup record distinguishes the tested Git Bash commands from the added PowerShell example.

## Flow metrics

| Week (start date) | Throughput (items Done) | Avg. cycle time (days) | Max item age (days) | WIP breaches | Notes |
|---|---|---|---|---|---|
| | | | | | |

## Client and requirement reviews

| Date | Type (client / independent requirement review) | Participants | Items reviewed | Outcome | Change-log refs |
|---|---|---|---|---|---|
| 2026-12-17 | Independent requirement review | Student from another team (name not published), Okay Sezer | #5 (REQ-02) | Before any code was written. The rules were clear in general, with three open points: (1) the result for an invalid technician ID, (2) whether simultaneous assignment is checked in a unit or an integration test, (3) the result for a missing `X-User-Id`. All three are now answered in the SRS and in #5 | CH-006 |
| 2026-12-17 | Independent requirement review | Student from another team (name not published), Okay Sezer | #6 (REQ-03, REQ-09, REQ-12) | Before any code was written. The reviewer checked all example dates and found them correct. Three open points: (1) whether the 30 minutes of the at risk rule are working minutes, (2) a ticket raised from High to Critical could be overdue at once, (3) whether public holidays are skipped. (1) and (3) are now written clearly, (2) changed the rule | CH-007 |
| 2026-12-17 | Client review (written) | Recep Göktuğ Avcı (client representative, role-played), Okay Sezer | Priority change rules (REQ-03) | All three rules accepted, see [elicitation](elicitation.md) round 6 (F15 to F17) | CH-007 |

## Releases

| Version / Tag | Date | Commit | Included items | CI run | Notes |
|---|---|---|---|---|---|
| | | | | | |
