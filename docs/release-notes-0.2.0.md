# v0.2.0 release notes

Status: candidate for #42. No release tag or final client acceptance has been recorded yet.

## Changes since v0.1.0

- Ticket owners can reopen a resolved ticket within the documented three-business-day window, at most twice. Reopening resets the SLA cycle and clears the old escalation (#9, REQ-06).
- The first assignment records the first response. The API reports its deadline and whether the response was late; an unknown historical first-response time remains unknown (#30, REQ-08).
- Classification requires the version the caller last read. Stale versions return 409 without overwriting newer data; missing or fractional versions return 400 (#35, REQ-15).
- Overdue HIGH and CRITICAL tickets are escalated to the supervisor once per SLA cycle. The dashboard shows the escalation time. Tickets held while still on time do not escalate while their clock is stopped; reopening allows a new escalation (#45, REQ-16).
- Acceptance, permission and load-check evidence, independent setup reporting, and setup instructions have been updated (#25, #36, #38).

## Upgrade and API notes

Classification clients must include the current integer `version`. Escalation also increments a ticket's version. After a 409, fetch the ticket again, reconsider the intended change and use its current version; do not assume that blindly retrying is safe or that only one conflict is possible.

The PostgreSQL schema adds `reopen_count` (default 0), `reopened_at`, `first_response_deadline`, `first_response_at` and `escalated_at` compared with v0.1.0. The configured Hibernate `update` mode applies additive schema changes at startup. Historical first-response timestamps are not invented. Existing overdue urgent tickets may be escalated when the scheduler runs.

Back up the database before upgrading. Deploy the CI-produced image identified by the exact release commit, using the README's packaged-image instructions and the same database volume. Never use the test datasource or `create-drop` against an application database. Application rollback alone does not reverse schema changes; preserve a pre-upgrade backup and verify database compatibility before restoring an old image.

## Known limitations

- Identity and roles are simulated; there is no real login or university SSO. External email/SMS delivery is out of scope.
- Business-time rules exclude weekends but do not model public holidays.
- The independent setup result is participant-reported (6 min 17 sec); terminal output was not retained.
- The independent requirements review for escalation occurred after implementation; the deviation is recorded in the evidence index.
- Final CI-image verification, the exact tag/commit mapping and Göktuğ's client acceptance remain pending. See [release validation](release-42-validation.md).
