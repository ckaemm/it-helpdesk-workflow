# Final release validation — #42

## Baseline verification (not the final release)

On 25 December 2026, the current main revision `54e01f91cbb4129e7a3931650da2118b40533be6` passed:

| Database | Command | Result |
|---|---|---|
| H2 | `mvn -B -ntp clean verify` | 247 tests, 0 failures, 0 errors, 0 skipped |
| PostgreSQL 16.16 | The same command with the datasource overrides below | 247 tests, 0 failures, 0 errors, 0 skipped |

The PostgreSQL run used an isolated `postgres:16-alpine` container, a dedicated `helpdesk_test` database and loopback port 25442. The test configuration creates and drops tables; no application/demo database was used.

```sh
mvn -B -ntp clean verify \
  -Dspring.datasource.url=jdbc:postgresql://localhost:25442/helpdesk_test \
  -Dspring.datasource.username=helpdesk_test \
  -Dspring.datasource.password=helpdesk_test \
  -Dspring.datasource.driver-class-name=org.postgresql.Driver
```

The credentials above belong only to the disposable local test environment. Local console logs were saved as `/tmp/issue42-baseline-h2.log` and `/tmp/issue42-baseline-pg16.log`; these machine-local paths are not shared evidence links. [Main CI for this revision](https://github.com/ckaemm/it-helpdesk-workflow/actions/runs/51829804488) also passed.

## v0.2.0 candidate verification — 26 December 2026

Escalation (#45, PR #46) merged at `6dd60eecd026899b0f881cf63846a678f39fe3cb`; [main CI](https://github.com/ckaemm/it-helpdesk-workflow/actions/runs/51952201811) passed. Candidate `56e863f496507864b1403936a2b8e6978e42a6cb` is based on `3919f02a3f60ef63f10a3778952175f4d01983a1`, which adds process documentation and also has [successful main CI](https://github.com/ckaemm/it-helpdesk-workflow/actions/runs/51953136789). The candidate changes the Maven version to 0.2.0 and adds [release notes](release-notes-0.2.0.md); application behavior is unchanged.

| Check | Result |
|---|---|
| `mvn -B -ntp clean verify` on H2 | 263 passed; no failures, errors or skips |
| Same command on isolated PostgreSQL 16.16 with the datasource overrides above | 263 passed; no failures, errors or skips |
| Core line coverage, PostgreSQL run | 460/467 lines (98.50%) in domain and service: 338/341 and 122/126 respectively. Excludes controller, DTO, configuration and bootstrap code. |
| Local image | Repository Dockerfile, `it-helpdesk:issue42-0.2.0-56e863f`, revision label `56e863f`. This is not a hosted CI release artifact. |
| Health and new workflow | UP; create, classify, assign, start, resolve and reopen succeeded. First assignment recorded a response; reopening count became 1. |
| Live escalation | A controlled SQL fixture backdated only synthetic ticket 2's deadline. The real scheduler escalated it after 29.396 seconds of observation; the dashboard showed the same timestamp. |

The [test summary](evidence/release42/candidate-test-summary.txt) retains exact console summary lines. Full local logs were `/tmp/issue42-v020-h2.log` and `/tmp/issue42-v020-pg16.log`; these are not shared evidence links. These checks ran against the source commit above, not a future merge revision.

### Upgrade from v0.1.0

The v0.1.0 CI image `it-helpdesk:0.1.0-745fe7fb526cb86d107cf253aefa200b21c8a3a8` created six synthetic tickets through the API in NEW, ASSIGNED, IN_PROGRESS, ON_HOLD, RESOLVED and CLOSED states. A fresh isolated Compose project (`release42-check`, HTTP on loopback port 28442) used PostgreSQL 16.16 and its own volume. No demo database was reused. The old image runs as linux/amd64 on this arm64 host; the locally built candidate uses arm64.

Before replacing the app, a `pg_dump` backup was saved locally. The database container and volume were retained while the application image changed to the 0.2.0 candidate with `JPA_DDL_AUTO=update`. Health returned UP. Every original ticket field and complete history array matched the pre-upgrade API snapshot; the count remained six. New escalation timestamps were null and reopening counts were zero. Historical first-response timestamps were not fabricated.

Retained synthetic evidence:

- [Original v0.1.0 records and histories](evidence/release42/v010-records.json)
- [Matching records after upgrade](evidence/release42/v020-preserved-records.json)
- [New candidate workflow responses](evidence/release42/v020-workflow.json)
- [Live escalation and dashboard response](evidence/release42/v020-escalation.json)

This verifies representative old records and an additive schema upgrade, not every external database state or reversal of schema changes. Preserve a database backup before deployment. Review services were stopped after the checks; their isolated database volume was retained.

## Tagged v0.2.0 package verification — 27 December 2026

| Item | Verified value |
|---|---|
| Tag and source | [v0.2.0](https://github.com/ckaemm/it-helpdesk-workflow/tree/v0.2.0), `6ed2e8b696197b277ad26fe6fe6d6bc5670535d5` on main |
| Main CI | [52096437937](https://github.com/ckaemm/it-helpdesk-workflow/actions/runs/52096437937), successful |
| Downloaded CI artifact | [17970537880](https://github.com/ckaemm/it-helpdesk-workflow/actions/runs/52096437937/artifacts/17970537880), `it-helpdesk-0.2.0-6ed2e8b696197b277ad26fe6fe6d6bc5670535d5` |
| Loaded image tag | `it-helpdesk:0.2.0-6ed2e8b696197b277ad26fe6fe6d6bc5670535d5` |
| Image ID | `sha256:6e2a8e3b2d40c00c94fcdf1fbb37b91490d5e0e6d2737d2c8a3cc7c3f106edbd` |
| Image revision label | `6ed2e8b696197b277ad26fe6fe6d6bc5670535d5` |
| Downloaded `it-helpdesk.tar.gz` SHA-256 | `3c493b53173f694efd513b68586052c41449eec6512ab41dc7ea704a9c8d6760` |
| Platform | CI linux/amd64 image, tested with Docker on an arm64 host |
| Exact-commit verification | 263 tests passed on H2 and 263 on PostgreSQL 16.16, zero failures/errors/skips |

The full Maven suites were rerun from a detached checkout of the exact merge commit. [Saved test summaries](evidence/release42/final-v020/test-summary.txt) identify that revision and execution times. The downloaded CI image was loaded and deployed without rebuilding it. Its startup log identified HelpdeskApplication v0.2.0; the running container's image ID matched the loaded image.

For the final package check, a fresh isolated PostgreSQL volume was initialized by the actual v0.1.0 CI image. Six tickets and their history were created, then a local database backup was taken. The database container and volume remained unchanged when the application was replaced by the downloaded v0.2.0 image. All original fields and history arrays matched; health was UP. A new ticket then completed create, classify, assign, start, resolve and reopen, including first-response recording.

A controlled fixture backdated only synthetic ticket 2's resolution deadline in this isolated database. The real scheduler escalated it after 50.922 seconds of observation; the dashboard showed the same timestamp. A stale-version start request returned 409 without mutation, and a refreshed request returned 200. These were verification fixtures, not real incidents or client actions.

Final-package evidence:

- [v0.1.0 original records](evidence/release42/final-v020/v010-records.json)
- [Preserved records after CI-package upgrade](evidence/release42/final-v020/v020-preserved-records.json)
- [New workflow responses](evidence/release42/final-v020/v020-workflow.json)
- [Scheduler, dashboard and 409/retry evidence](evidence/release42/final-v020/escalation.json)

The annotated tag was pushed only after these checks, and its remote target was verified as the exact merge commit. The verification containers were stopped afterwards; isolated test data was retained. The packaged archive remains subject to GitHub artifact retention, so retain a copy for final submission.

## Client acceptance — 27 December 2026

Recep Göktuğ Avcı, the team's simulated client representative, [reported acceptance](https://github.com/ckaemm/it-helpdesk-workflow/issues/42#issuecomment-8122676211) for the v0.2.0 trial on 27 December 2026, 17:00–17:20 Europe/Istanbul (UTC+3). He explicitly accepted the release; the two future-version requests below do not block acceptance. This section summarizes his report, not an additional test run by Cemil. In the final report supplied to Cemil on 28 December, Göktuğ clarified that Claude Code executed the trial and drafted the acceptance comment; he read the results and made the acceptance decision. The [retained disclosure excerpt](evidence/release42/client-trial-disclosure.md) records that source. This was tool-executed verification with a human client decision, not an independently executed manual trial by Göktuğ.

His report identified source `6ed2e8b696197b277ad26fe6fe6d6bc5670535d5`; Claude Code downloaded the package from CI run 52096437937 as part of the trial. He reported the same archive SHA-256 as the table above and a matching image ID prefix (`sha256:6e2a8e3b2d40…`). The tool started it without rebuilding, using the tagged Compose files and an empty PostgreSQL 16.16 database on Windows 11, Docker 29.8.2, amd64. Startup identified v0.2.0 and health was UP.

### Reported checks

- Ticket creation returned 201/NEW; a missing title returned 400.
- Technician classification calculated response and resolution deadlines. Missing/unauthorized roles returned 403, missing version 400 and a stale version 409 without changing the ticket.
- Assignment set ASSIGNED and recorded the first response; requester assignment was rejected with 403.
- Resolution before starting returned 409, another technician's start returned 403 and a short resolution note returned 400; a valid resolution succeeded.
- Only the requester could reopen; two reopenings succeeded and a third returned 409. Closed tickets could not reopen. A reopened CRITICAL ticket received a fresh resolution deadline.
- Status history showed transitions in order with actors. An unassigned CRITICAL ticket became first-response-late after 15 minutes and stayed late after assignment.
- Technician/supervisor dashboard counts matched the API and held tickets were shown separately; requester/missing-role access returned 403.
- The tool-executed trial backdated one CRITICAL ticket's resolution deadline in an isolated synthetic database. The real scheduler escalated it within one minute; the dashboard showed the red row and escalation time. This was a controlled fixture, not a four-hour natural-duration test.

### Limits and retained material

The trial did not repeat the v0.1.0 database upgrade; the client relied on the package verification above. It did not test expiry of the three-business-day reopening window or automatic closure. The HIGH reopening deadline reset was inconclusive on Sunday because the old and new deadlines coincided. These are limits of this client session, not additional passing checks.

He reports retaining a 48-step request/response transcript and three dashboard screenshots. They were not attached to the source comment and are not stored in this repository; the linked comment is the available client acceptance evidence.

### Future-version requests

| Record | Client request | Current disposition |
|---|---|---|
| CH-015 | Allow a requester to explain why a ticket is being reopened, so the technician and history retain that context. | Proposed for a later version; not implemented or committed to v0.2.0. |
| CH-016 | Preserve earlier resolution notes when a reopened ticket is resolved again, rather than retaining only the latest note. | Proposed for a later version; not implemented or committed to v0.2.0. |

The client explicitly classified these as future-version requests rather than acceptance-blocking defects. See the [change log](change-log.md) for their source and status. Requirement details and implementation approval remain future work.

## Release completion

The tagged package verification and client acceptance are recorded. The current release notes now describe accepted v0.2.0; the immutable tag retains the historical pre-acceptance wording. [PR #52](https://github.com/ckaemm/it-helpdesk-workflow/pull/52) merged at `188bcd40e009825e44cae23628a1bb4e29b4cdb1` and closed #42 on 27 December 2026. Final report work remains under #27. The tag and application code are unchanged.

## Assistance

Codex prepared the version/release documents and ran verification in Cemil's workspace, checking test summaries, database version, coverage and synthetic before/after records. Local candidate checks and the subsequently downloaded, tagged CI package are distinguished. These checks are not independent participant setup or client acceptance; no application behavior changed and no TDD cycle is claimed. Codex also summarized the linked client report in English, preserving its untested cases, evidence availability and proposed requests; this does not represent independent execution of the client checks.
