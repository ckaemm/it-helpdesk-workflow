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

## Remaining release gates

- Obtain substantive peer review and successful CI before merging the version/release-note change.
- On the exact release commit on main, repeat H2/PostgreSQL verification and deploy the image from that commit's CI run. Record the full image tag, revision and run URL. The local candidate image above does not satisfy this gate.
- Göktuğ must try that exact package as client representative. Record his actual date, version, checks and acceptance/rejection. No client result has been received yet.
- Create the final tag on the verified main revision and add the tag/commit/CI mapping to the evidence index. #42 stays open until these gates are complete.

## Assistance

Codex prepared the version/release documents and ran verification in Cemil's workspace, checking test summaries, database version, coverage and synthetic before/after records. The local image is explicitly distinguished from the future CI package. These checks are not independent participant setup or client acceptance; no application behavior changed and no TDD cycle is claimed.
