# Requirements Elicitation Record

Issue: #1. This record is an input for the SRS (#2).

## 1. Overview

| Item | Value |
|---|---|
| Client | Simulated University IT Unit |
| Technique 1 | Written interview with the client representative (direct stakeholder interaction) |
| Technique 2 | Analysis of the current e-mail and spreadsheet workflow, using synthetic records |
| Interviewer | Okay Sezer (rounds 1–6), Cemil Koca (round 7), Okay Sezer (rounds 8 and 9) |
| Client representative | IT unit manager, **role-played by Recep Göktuğ Avcı** (team member) |
| Date | 2026-12-16 (rounds 1 to 5), 2026-12-17 (round 6), 2026-12-18 (round 7), 2026-12-24 (round 8), 2026-12-25 (round 9) |
| Form | Messages in nine rounds: 10 questions, then 4 and 3 follow-up questions, then 6 rules to confirm, then 1 question about the working day, then 3 rules about priority changes, 9 decisions on ticket transitions, 3 open team decisions and 6 escalation rules |
| Language | The interview was in Turkish. The answers are summarized here in English. |

The client is simulated. No real IT staff were interviewed and no real university data was used.

## 2. Technique 1: Written interview

### 2.1 Round 1

| # | Question | Answer (summary) |
|---|---|---|
| Q1 | How do requests arrive today, and what is the biggest problem? | By e-mail, WhatsApp groups and phone. Requests cannot be tracked, it is unclear who works on what, two people sometimes go to the same fault, and there is no record when a user says "I already reported this". |
| Q2 | Who assigns a ticket to a technician? | Both. Technicians can take tickets from the pool themselves. The manager can assign tickets that nobody took or that need special skills. |
| Q3 | What are the target resolution times? | Critical (campus network or student system is down) 2-4 hours. High (classroom or lab hardware fault) 8 hours, one business day. Medium (office computer problem, software installation) 24-48 hours. Low (new equipment, routine maintenance) 3-5 business days. |
| Q4 | Should there be a separate first response time? | Yes. Critical 15 minutes, High 1 hour, Medium and Low 4 hours. |
| Q5 | Should the time stop while a ticket is on hold? | Yes, for example when waiting for a part, for information, or for the user to be available. |
| Q6 | How long and how many times can a resolved ticket be reopened? | Within 3 business days and at most 2 times. At the third attempt the user should open a new ticket, or the manager should be notified. |
| Q7 | Who closes a ticket? | The technician marks it as resolved and the requester confirms. If the requester does nothing for 3 business days, the system closes it. |
| Q8 | What should happen with overdue urgent tickets? | Warn the technician 30 minutes before the deadline. When the deadline passes, alert the IT manager and the head of the related unit, and keep the ticket at the top of the panel. |
| Q9 | Should faults close to a lecture come first? | Yes. A projector, smart board or sound fault that stops a lecture is critical. |
| Q10 | What should the dashboard show? | Open critical and overdue tickets, open tickets per technician, faults per faculty or building, monthly average resolution time and user satisfaction. |

### 2.2 Round 2 (follow-up)

Round 2 was used to clear up conflicts and unclear points from round 1.

| # | Question | Answer (summary) |
|---|---|---|
| F1 | Classroom faults were called High in Q3 and Critical in Q9. Can it be Critical when a lecture is about to start, and High otherwise? | Yes. Critical if there is a lecture now or within 30 minutes. High if the room is empty and has no lecture that day. |
| F2 | Can we use one value per priority: 4 hours, 8 hours, 48 hours, 5 business days? | Yes, these values are realistic. |
| F3 | Does the time run 24/7 or only in working hours? | Critical runs 24/7. High, Medium and Low run only in working hours, 08:30-17:30. |
| F4 | Can building statistics and user satisfaction be left out of the first version? | Yes. Open tickets and technician workload are enough for the first version. |

### 2.3 Round 3 (follow-up)

Round 3 was used for the questions that were still open after round 2.

| # | Question | Answer (summary) |
|---|---|---|
| F5 | Medium is 48 working hours, which is longer than Low. Can Medium be 2 business days? | Yes. Medium is 2 business days (16 working hours). Low stays at 5 business days (40 working hours). |
| F6 | Which priority is used when the room has a lecture later that day, but not within 30 minutes? Can it start as High and become Critical 30 minutes before the lecture? | Yes. It starts as High. If it is not solved 30 minutes before the lecture, the system raises it to Critical automatically. |
| F7 | Can the alerts for overdue urgent tickets be added after the first version? | Yes. Showing the most critical tickets in red on the dashboard is enough for the first version. Automatic e-mail and SMS alerts can wait for the second version. |

### 2.4 Round 4 (confirmation)

In round 4 the team proposed rules for points that the earlier answers did not cover. The client representative accepted all of them.

| # | Proposed rule | Answer (summary) |
|---|---|---|
| F8 | The first response is the first assignment to a technician | Accepted. The user should see that the request was assigned. |
| F9 | The resolution time starts when the ticket is classified | Accepted. |
| F10 | The resolution time starts again when a ticket is reopened | Accepted. This gives the technician a fair time. |
| F11 | The supervisor can do every status change of a technician and can close a resolved ticket | Accepted, also without waiting for the user's confirmation. |
| F12 | Only technicians and the supervisor can see the dashboard | Accepted. Students and academic staff must not see it. |
| F13 | In the first version a technician raises a classroom fault to Critical by hand, 30 minutes before the lecture | Accepted. The automatic rule can wait for the second version. |

### 2.5 Round 5 (working day)

This question came from the review of this document.

| # | Question | Answer (summary) |
|---|---|---|
| F14 | 08:30-17:30 is 9 hours, but 2 business days are counted as 16 hours. Should the lunch break be subtracted? | Yes. Working time is 08:30-12:30 and 13:30-17:30, which is 8 hours per day. A Medium ticket that starts on Monday at 08:30 is due on Tuesday at 17:30. |

### 2.6 Round 6 (priority changes)

These rules came from the independent review of #6 and from the review of PR #19. The client representative accepted all three.

| # | Proposed rule | Answer (summary) |
|---|---|---|
| F15 | When the priority is raised, the new time starts at the moment of the change, but the deadline never moves later | Accepted. A High ticket with 1 hour left must not win 3 extra hours when it becomes Critical. |
| F16 | When the priority is lowered, the deadline never moves earlier. Example: a ticket due on Thursday at 10:00 keeps this deadline when it is lowered to Medium on Wednesday | Accepted. A lowered ticket must not become overdue for no reason. |
| F17 | A ticket whose deadline has passed stays overdue when its priority changes | Accepted. Reports must not show an overdue ticket as on time. |

### 2.7 Round 7

After the [independent review](issue-8-independent-review.md), Recep Göktuğ Avcı answered all nine questions as the simulated client representative on 18 December 2026. The table summarizes his [written response in Turkish](https://github.com/ckaemm/it-helpdesk-workflow/issues/8#issuecomment-7828175474) in the original order.

| ID | Question | Client decision |
|---|---|---|
| F18 | Which priority applies during a hold? | Count each interval under its own priority. Friday 16:30 HIGH to Monday 08:30, then CRITICAL until 09:30, gives two hours of credit instead of 65. |
| F19 | Is a hold reason mandatory? | Yes. Reject blank reasons and show the reason in history. A preset reason list can wait until version two. |
| F20 | How long must a resolution note be? | From 15 to 2,000 characters inclusive. |
| F21 | What happens to risk during a hold? | Freeze remaining time and retain the SLA state, including AT_RISK and BREACHED. Time passing alone must never create a breach during a hold. The dashboard must distinguish held tickets from active work. |
| F22 | What if resolution happens outside working hours? | Preserve Istanbul local time. Both Friday and Saturday at 20:00 lead to Wednesday at 20:00. Thursday 10:00 leads to Tuesday 10:00. |
| F23 | When must automatic closure run? | Within ten minutes after expiry. Reject late reopening even if the job has not run yet. |
| F24 | When is classification required? | Require category and priority before starting work. Assignment can happen earlier because it counts as the first response. |
| F25 | Can a reopened ticket be resolved directly? | Yes, with the same required resolution note. |
| F26 | Can a supervisor close without owner confirmation? | Yes, with a mandatory reason visible in history because closure ends the right to reopen. Owners need no reason to confirm their own solution. |

### 2.8 Round 8

Recep Göktuğ Avcı answered three open team decisions as the simulated client representative on 24 December 2026, in written comments on the issues.

| ID | Question | Client decision |
|---|---|---|
| F27 | Are the targets of the non-functional requirements acceptable (TD-7)? | Accepted, NFR-01 to NFR-06 as written. This accepts the targets, not the results. A setup time for NFR-06 is still missing. ([comment](https://github.com/ckaemm/it-helpdesk-workflow/issues/36#issuecomment-8036083210)) |
| F28 | Are the counting and the order of the dashboard list correct (TD-9)? | Confirmed as written. Overdue work comes first. ([comment](https://github.com/ckaemm/it-helpdesk-workflow/issues/10#issuecomment-8036082475)) |
| F29 | What happens to the first response when the priority changes (TD-10)? | Confirmed as written. Before the first assignment a new priority changes the deadline, and the time counts from the creation. A raised ticket can be late at once, and a lowered ticket can be on time again. The client accepted this difference from the resolution deadline (F15, F17). After the first assignment and the first classification the result stays fixed. ([comment](https://github.com/ckaemm/it-helpdesk-workflow/issues/30#issuecomment-8036081758)) |

### 2.9 Round 9

The team proposed six rules for the escalation (CH-014). Recep Göktuğ Avcı answered them as the simulated client representative on 25 December 2026 in a written message. All six were accepted as proposed.

| ID | Question | Client decision |
|---|---|---|
| F30 | Which priorities are escalated? | Only High and Critical. With Medium and Low there would be too many warnings, and nobody would look at them. |
| F31 | How often and how fast? | Once per ticket, at most 10 minutes after the deadline. Repeated warnings distract. |
| F32 | What happens to a ticket on hold? | It is not escalated if it was not overdue before the hold. The time is stopped, so an escalation would be unfair to the technician. |
| F33 | What happens when the priority changes? | A lowered priority keeps the escalation, because removing it would hide the delay. An overdue ticket that is raised to High or Critical is escalated. |
| F34 | What happens after a reopening? | The old escalation is removed and the time starts again. The ticket can be escalated again. |
| F35 | How does the supervisor see it? | Only on the dashboard in this version. Messages can be added later. |

## 3. Technique 2: Analysis of the current workflow

### 3.1 Observation focus

We checked whether the current way of working can answer these questions:

1. Who owns the request?
2. What is its current state?
3. When was it reported, answered and solved?
4. Was the same fault reported before?

### 3.2 Sample records

**These records are synthetic.** They were written for this project, based on the problems described in Q1. They show how such a list behaves. They are not evidence about a real unit.

| Row | Received | Channel | Reported by | Problem | Owner | Status | Solved |
|---|---|---|---|---|---|---|---|
| 1 | 07.12 09:10 | E-mail | Lecturer A | Projector in B-104 does not turn on | Tech 1 | done | 07.12 |
| 2 | 07.12 | Phone | Lab assistant | B-104 projector broken | Tech 2 | done | 07.12 |
| 3 | 08.12 | WhatsApp | Lecturer B | No internet in office | | | |
| 4 | 08.12 14:20 | E-mail | Student C | Cannot log in to student system | Tech 1 | waiting | |
| 5 | 09.12 | Phone | Office staff D | Printer does not print | Tech 3? | ok | |
| 6 | 10.12 10:05 | E-mail | Lecturer A | B-104 projector broken again | | new | |
| 7 | 11.12 | WhatsApp | Lecturer B | Still no internet, I told you on Tuesday | Tech 2 | in progress | |
| 8 | 11.12 16:45 | E-mail | Office staff E | Please install statistics software | Tech 3 | waiting | |

### 3.3 Findings

| ID | Finding | Rows | What the system needs |
|---|---|---|---|
| W1 | The same fault was recorded twice and two technicians worked on it | 1, 2 | One shared list and one owner per ticket |
| W2 | Some requests have no owner, or the owner is not certain | 3, 5, 6 | Explicit assignment |
| W3 | Status words are free text ("done", "ok", "waiting") | all | A fixed set of statuses |
| W4 | The time is often missing, so response and resolution times cannot be measured | 2, 3, 5, 7 | Automatic timestamps |
| W5 | A fault that came back was entered as a new row without a link to the old one | 1, 6 | Controlled reopening |
| W6 | "Waiting" does not say what is being waited for | 4, 8 | An on-hold state |
| W7 | There is no priority, so a lecture problem looks the same as a software request | all | Classification with a priority |

### 3.4 How the two techniques support each other

The interview gave the rules and target values (Q2-Q9). The workflow analysis showed which data is missing today (status, owner, time, priority). W1 and W2 match the problems described in Q1. W3, W4 and W7 were not mentioned directly in the interview.

## 4. Conflicts and unclear points

| ID | Conflict or unclear point | Resolution | Status |
|---|---|---|---|
| C1 | Classroom faults were High in Q3 but Critical in Q9 | Critical if there is a lecture now or within 30 minutes, otherwise High (F1, F6) | Resolved |
| C2 | Resolution times were ranges, which cannot be tested | One value per priority (F2, F5) | Resolved |
| C3 | It was not clear if time runs at night | Critical 24/7, others 08:30-17:30 (F3) | Resolved |
| C4 | The dashboard wishes were larger than the MVP | Building statistics and satisfaction are deferred (F4) | Resolved |
| C5 | The proposal allows reopening for 7 days, the client wants 3 business days and at most 2 times | The client's rule is used. The proposal example and issue #9 need an update | Resolved |
| C6 | Issue #5 lets a technician assign a ticket to anyone, the client expects technicians to take tickets for themselves | Technicians assign to themselves, the supervisor assigns to anyone (Q2). Issue #5 needs an update | Resolved |
| C7 | After F2 and F3, Medium (48 working hours) was longer than Low (5 business days) | Medium is 16 working hours, Low is 40 working hours (F5) | Resolved |
| C8 | F6 asks the system to raise the priority automatically, but the system does not know the lecture timetable | In the first version a technician or the supervisor changes the priority by hand. The automatic rule is planned as a tracked requirement change, together with the escalation policy | Resolved, confirmed in F13 |
| C9 | The client counted 8 working hours per day, but 08:30-17:30 is 9 hours | The lunch break 12:30-13:30 is not counted (F14) | Resolved |

## 5. Assumptions

| ID | Assumption |
|---|---|
| A1 | Business days are Monday to Friday. Public holidays are not handled in the first version. |
| A2 | First response times use the same clock as resolution times: 24/7 for Critical, working hours for the others. |
| A3 | The system does not know the lecture timetable. A technician or the supervisor chooses the priority using the rules in F1 and F6. |
| A4 | "IT manager" in the interview is the Supervisor role in the system. |
| A5 | E-mail and SMS are out of scope. Overdue tickets are only highlighted on the dashboard. |
| A6 | High is 8, Medium is 16 and Low is 40 working hours. With the lunch break from F14 this is exactly 1, 2 and 5 business days. Example: a High ticket classified on Friday at 16:30 uses 1 hour on Friday and 7 hours on Monday, so its deadline is Monday at 16:30. |
| A7 | The 3 business day windows for reopening and automatic closing are the same window. It is counted in days and not in working hours, so it ends at the same time of day. Example: a ticket resolved on Thursday at 10:00 can be reopened until Tuesday at 10:00, and it is closed automatically after that. |

## 6. Dependencies

- Deadlines depend on classification, because the target time comes from the priority.
- Pausing the time depends on the `ON_HOLD` transition.
- Reopening and automatic closing both depend on the time of resolution and on the business day calendar.
- The dashboard depends on deadlines and assignment.

## 7. Requirement candidates

These are candidates. Final IDs and wording will be set in the SRS (#2).

| ID | Candidate | Source | Issue | Status |
|---|---|---|---|---|
| EC-01 | Every request is stored as one ticket with a creation time and a status | Q1, W3, W4 | #3 | Confirmed |
| EC-02 | A technician can assign an unassigned ticket to themselves | Q2 | #5 | Confirmed |
| EC-03 | A supervisor can assign a ticket to any technician | Q2 | #5 | Confirmed |
| EC-04 | A ticket has at most one owner at a time | Q1, W1 | #5 | Confirmed |
| EC-05 | A ticket has a category and a priority (Low, Medium, High, Critical) | Q3, W7 | #4 | Confirmed |
| EC-06 | A classroom fault is Critical if there is a lecture now or within 30 minutes, otherwise High | Q9, F1, F6 | #4 | Confirmed |
| EC-07 | Resolution targets: Critical 4 hours, High 8, Medium 16 and Low 40 working hours | Q3, F2, F5 | #6 | Confirmed |
| EC-08 | First response targets: Critical 15 minutes, High 1 hour, Medium and Low 4 hours. The first assignment to a technician counts as the response | Q4, F8 | New issue, opened after the SRS review (#2) | Confirmed |
| EC-09 | Time runs 24/7 for Critical and in working hours (08:30-12:30 and 13:30-17:30, Monday to Friday) for the others | F3, F14 | #6 | Confirmed |
| EC-10 | Time stops while a ticket is `ON_HOLD` | Q5, W6 | #6, #8 | Confirmed |
| EC-11 | The requester can reopen a resolved ticket within 3 business days, at most 2 times | Q6, W5 | #9 | Confirmed |
| EC-12 | After 2 reopenings the request is rejected and the user is told to open a new ticket | Q6 | #9 | Confirmed |
| EC-13 | The requester confirms the solution and the ticket becomes `CLOSED` | Q7 | #8 | Confirmed |
| EC-14 | A resolved ticket is closed automatically after 3 business days without a reaction | Q7 | #8 | Confirmed |
| EC-15 | A ticket is shown as at risk 30 minutes before its deadline | Q8, proposal C5 | #6, #10 | Confirmed |
| EC-16 | The dashboard shows open critical tickets, overdue tickets and open tickets per technician | Q10, F4 | #10 | Confirmed |
| EC-17 | Overdue urgent tickets are shown in red on the dashboard | Q8, F7 | #10 | Confirmed |
| EC-18 | An unsolved classroom fault is raised from High to Critical 30 minutes before the lecture | F6 | No issue yet | Planned as a requirement change (C8) |
| EC-19 | The resolution time starts at classification and starts again when a ticket is reopened | F9, F10 | #6, #9 | Confirmed |
| EC-20 | The supervisor can do every status change of a technician and can close a resolved ticket without the requester's confirmation | F11 | #8 | Confirmed |
| EC-21 | Only technicians and the supervisor can see the dashboard | F12 | #10 | Confirmed |
| EC-22 | Raising the priority never moves the deadline later, lowering it never moves the deadline earlier, and a passed deadline does not move | F15, F16, F17 | #6 | Confirmed |
| EC-23 | Split holds by priority and freeze remaining time and risk | F18, F21 | #8, #10 | Confirmed |
| EC-24 | Require and retain hold and supervisor closure reasons | F19, F26 | #8 | Confirmed |
| EC-25 | Classify before work, allow assignment earlier, require 15–2,000 characters for both resolution paths | F20, F24, F25 | #8 | Confirmed |
| EC-26 | Share the Istanbul cutoff for reopening and automatic closure, with up to ten minutes for the job | F22, F23 | #8, #9 | Confirmed |
| EC-27 | An overdue High or Critical ticket is escalated once and shown to the supervisor on the dashboard | Q8, F30 to F35 | #45 | Confirmed |

**Deferred:** faults per building, user satisfaction and monthly average resolution time (Q10, F4), e-mail and SMS alerts for overdue tickets (F7, F35).

## 8. Limitations

- The client representative is a team member, so the answers may be influenced by knowledge of the project.
- Only one stakeholder was interviewed. Requesters, technicians and the department or lab coordinator were not asked directly.
- The workflow records are synthetic. They cannot show how often a problem really happens.
