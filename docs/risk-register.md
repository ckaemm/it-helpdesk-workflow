# Risk Register

The risks, owners and ratings are from the [proposal](proposal.md#8-initial-risk-register) of 15 December 2026. The initial outcome snapshot was checked on 26 December 2026; release status and the limits of process evidence were updated on 28 December 2026 for #27. This register was written near the end of the project, not maintained at every checkpoint.

| ID | Risk | Owner | Likelihood / Impact | What happened | Status |
|---|---|---|---|---|---|
| R1 | Scope creep from deferred features | Recep Göktuğ Avcı | High / High | CH-005 kept statistics and messages out of the first version. The escalation was added later as a tracked change (CH-014), without e-mail or SMS | Controlled |
| R2 | Unfinished work at the deadline | Recep Göktuğ Avcı | Medium / High | All 16 system requirements are implemented. The final release v0.2.0 was accepted and #42 closed through [PR #52](https://github.com/ckaemm/it-helpdesk-workflow/pull/52) on 27 December. Final report consolidation and submission under #27 remain open | Open |
| R3 | Unclear transition and reopening rules lead to rework | Okay Sezer | Medium / High | It happened. Independent reviews and client answers changed rules of #8 and #9 (CH-008 to CH-010). DEF-006 needed another client decision (CH-011) | Happened, solved |
| R4 | Time rules are hard to test | Okay Sezer | Medium / Medium | The time comes from an injected `Clock`, and the tests use fixed times | Controlled |
| R5 | CI is broken or slow | Cemil Koca | Low / High | Three expected red runs on the branch of PR #20 ([EV-007](evidence-index.md#failed-ci-runs)). One run on `main` was cancelled by the next push, and PR #28 changed the setting (CH-013). The recorded follow-up contained no overlapping main runs, so cancellation prevention under that condition is not demonstrated | Mitigation implemented; overlap verification pending |
| R6 | Different computers of the members | Cemil Koca | Medium / Medium | It happened. PostgreSQL could not be reached from the host (DEF-003). The setup was fixed and checked on Windows | Happened, solved |
| R7 | Uneven Spring Boot experience | All | Medium / Medium | The records do not show an item that was delayed for this reason | Not observed |
| R8 | Simulated client is not available | Recep Göktuğ Avcı | Low / Medium | The client answered in all nine rounds. For CH-014 the code was written before the answer, and nothing had to change. Göktuğ accepted v0.2.0 on 27 December after evaluating the [tool-executed trial](release-42-validation.md#client-acceptance--27-december-2026) | Controlled |
