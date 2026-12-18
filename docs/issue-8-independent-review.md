# Independent requirements review for issue #8

**Review complete · Client decisions recorded on 18 December 2026**

The reviewer identified a timing problem in REQ-10. A priority change just before work resumes can cause the system to count an entire weekend as paused time, even if the ticket was at HIGH priority throughout the weekend. The example below shows why the choice of rule matters.

| Record | Details |
|---|---|
| Recorded | 17 December 2026 by Cemil Koca, before implementation of [issue #8](https://github.com/ckaemm/it-helpdesk-workflow/issues/8) |
| Reviewer | Computer Engineering student from a different project team, recorded anonymously with permission |
| Method | Written response in Turkish to 12 questions about a plain-language description of the workflow. The reviewer considered the system from a user's perspective. |
| Scope | Roles, ticket transitions, resolution notes, pauses, closure, concurrent actions and history |
| Comparison baseline | [SRS at 09508eb](https://github.com/ckaemm/it-helpdesk-workflow/blob/09508eb/docs/srs.md), including DT-1 and TD-4, and the [client interview record](elicitation.md) |

The first section summarizes the student's answers in English. The requirement references, worked example and follow-up questions were added during project analysis. The reviewer did not approve changes on behalf of the client.

## Reviewer's feedback

The reviewer found the overall workflow clear. The question numbers below refer to the independent questionnaire, separate from the client interview numbering.

| Question | Feedback | Related rules |
|---|---|---|
| 1. Transitions | Let owners cancel mistaken or unnecessary requests while NEW or ASSIGNED. Consider letting a technician return a ticket to the queue or hand it over. Explain why an ON_HOLD ticket must return to IN_PROGRESS before resolution while a REOPENED ticket can go directly to RESOLVED. | DT-1, REQ-02, REQ-05 |
| 2. Permissions | Roles are generally clear. Consider how a supervisor should handle spam or duplicate tickets without taking them through the full resolution workflow. | REQ-05, DT-1 |
| 3. Resolution notes | A single character or a generic answer such as “Done” gives little information. Consider a minimum of 15–20 characters and an optional resolution category for reporting. | REQ-05 |
| 4. Paused time | Stopping the clock for delays outside the technician's control is fair. The distinction between working hours and continuous time for CRITICAL tickets is clear. | REQ-09, REQ-10 |
| 5. Reasons for a hold | Require a reason visible to the owner and supervisor. Suggested a reason list plus a short explanation and a supervisor alert after a prolonged hold, for example 3–5 business days. | REQ-10, REQ-14 |
| 6. Priority during a hold | Applying the final priority to the entire pause can give excessive credit. Count each interval using the priority in effect during that interval. | REQ-03, REQ-09, REQ-10 |
| 7. Risk during a hold | Keep the risk warning visible alongside ON_HOLD when only 20 minutes remain so the technician knows how little time is left on resumption. | REQ-10, REQ-12 |
| 8. Automatic closure | Three business days is reasonable. Specify the exact cutoff when resolution occurs outside working hours or at the weekend. | REQ-06, REQ-11 |
| 9. Early closure | Normally allow the owner the full response window. If supervisors can close earlier, limit this to exceptions and require a reason. | REQ-05, REQ-06, TD-4 |
| 10. Concurrent actions | The first successful change should stand. Preserve a user's draft note after a conflict and consider naming the current assignee when another technician wins a simultaneous assignment. | REQ-02, REQ-15 |
| 11. History | Include reasons for holds and reopening, resolution notes, priority changes, assignments and transfers so later reviewers can explain delays. | REQ-14 |
| 12. Overall assessment | Clarify whether work can start without a priority. The reviewer favored requiring one, repeated the concerns about transitions and early closure, and warned that owners might miss the response window without notifications. The main suggestions were cancellation, splitting pauses by priority and stronger documentation of holds and resolutions. | REQ-04, REQ-05, REQ-10, REQ-11 |

## Worked example for the client

All times are local to Istanbul. This example makes the Monday change time explicit so the two calculations can be compared.

| Event | Time | Count under the proposed interval rule |
|---|---|---|
| A HIGH ticket goes on hold | Friday 18 December 2026, 16:30 | Counting starts |
| Priority changes to CRITICAL | Monday 21 December, 08:30 | 1 working hour elapsed on Friday, from 16:30 to 17:30 |
| Work resumes | Monday 21 December, 09:30 | 1 additional hour elapsed at CRITICAL priority |

Under the original REQ-10 wording, the priority at resumption applies to all **65 elapsed hours**. The reviewer's proposal counts **2 hours**. The difference is 63 hours of pause credit. These figures compare proposed behavior before implementation. They are not observed test results.

The client accepted the interval rule (F18). During implementation, check how the pause credit interacts with [CH-007](change-log.md). A priority increase already recalculates the deadline from the change time, capped at the existing deadline. Check that time before the change is not credited twice and that an existing breach remains visible.

## Questions sent to the client representative

Cemil sent the following nine questions to Recep Göktuğ Avcı, the simulated client representative. The [client reply](https://github.com/ckaemm/it-helpdesk-workflow/issues/8#issuecomment-7828175474) is summarized in [round 7, F18–F26](elicitation.md#27-round-7). The table preserves the questions as sent.

| No. | Decision requested | Baseline when asked or test case |
|---|---|---|
| 1 | Should a priority change split a hold into separately counted intervals? | REQ-10 previously used the priority at resumption. See the 65-hour versus 2-hour example above. |
| 2 | Should a reason be required to put work on hold? | DT-1 previously had no extra condition for this transition. |
| 3 | Should a resolution note require at least 15 characters? | REQ-05 previously required nonblank text of at most 2,000 characters. The reviewer suggested 15–20 as a possible minimum. |
| 4 | Should remaining time and the risk indication freeze during a hold? | Check that a ticket with 20 minutes remaining still shows AT_RISK while paused. |
| 5 | Should the three-business-day window preserve local time for evening and weekend resolutions? | Proposed examples for Friday 18 December and Saturday 19 December at 20:00 both end on Wednesday 23 December at 20:00. |
| 6 | Is the ten-minute automatic closure limit acceptable? | TD-6 awaited confirmation. Reopening remains possible at the exact cutoff, subject to the reopening limit. |
| 7 | Must both category and priority be set before work starts? | DT-1 previously allowed the assignee or supervisor to start an ASSIGNED ticket without that condition. |
| 8 | Should REOPENED tickets pass through IN_PROGRESS before resolution? | DT-1 previously permitted direct resolution with a valid note. |
| 9 | Should supervisors retain early closure authority, and should a reason be mandatory? | F11 and TD-4 already authorize early closure. A CLOSED ticket cannot be reopened. |

## Scope and follow-up

The nine questions cover only part of the feedback. Cancellation, queue returns, technician-initiated transfers, duplicate handling, extra categories, alerts, draft preservation and richer history remain suggestions. Supervisor reassignment already exists. Email and SMS are outside the first release. No change to these boundaries has been approved through this review.

The team limits #8 to the agreed transition, history, hold and closure rules in [CH-008 to CH-010](change-log.md). The other suggestions above remain outside this increment. Reopening belongs to #9 and the dashboard to #10. Both use the rules in [the SRS](srs.md).

**Assistance record.** An AI assistant translated and summarized the Turkish response, mapped it to the project documents and checked the time calculations. The translation separates the reviewer's suggested range from the specific 15-character threshold sent to the client.
