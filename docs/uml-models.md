# UML Models

Issue: #2. The rules and requirement IDs come from [srs.md](srs.md).

| ID | Diagram | Shows |
|---|---|---|
| UML-1 | Use case diagram | Who uses the system and for what |
| UML-2 | Class diagram | The main domain classes and their relations |
| UML-3 | Sequence diagram, normal flow | From creating a ticket to resolving it |
| UML-4 | Sequence diagram, failure flow | Reopening a ticket that is not allowed |
| UML-5 | State diagram | The life of a ticket |

The diagrams show the design of the final release v0.2.0. All parts are in the code.

## UML-1: Use case diagram

```mermaid
flowchart LR
    requester["Requester"]
    technician["Technician"]
    supervisor["Supervisor"]
    timer["Timer (closing and escalation jobs)"]

    subgraph system["IT Help Desk System"]
        create(["Create ticket"])
        view(["View ticket and history"])
        close(["Confirm solution and close"])
        reopen(["Reopen ticket"])
        take(["Take ticket"])
        work(["Start, pause or continue work"])
        resolve(["Resolve ticket"])
        note(["Write resolution note"])
        classify(["Classify ticket"])
        assign(["Assign or reassign ticket"])
        dashboard(["View dashboard"])
        autoclose(["Close ticket automatically"])
        escalate(["Escalate overdue urgent ticket"])
    end

    requester --- create
    requester --- view
    requester --- close
    requester --- reopen

    technician --- view
    technician --- take
    technician --- work
    technician --- resolve
    technician --- classify
    technician --- dashboard

    view --- supervisor
    close --- supervisor
    work --- supervisor
    resolve --- supervisor
    classify --- supervisor
    assign --- supervisor
    dashboard --- supervisor

    autoclose --- timer
    escalate --- timer
    resolve -. "&lt;&lt;include&gt;&gt;" .-> note
```

Mermaid has no special use case diagram, so the actors are boxes, the use cases are rounded shapes and the large box is the system boundary.

**Rules.** A requester can create, view, confirm and reopen, but cannot classify, assign or resolve (REQ-02, REQ-04, REQ-05). A technician takes tickets only for themselves, while a supervisor can assign a ticket to any technician (REQ-02). Resolving always includes a 15–2,000 character resolution note (REQ-05). The closing job is an actor because it starts an action without a user (REQ-11).

The department or lab coordinator is not in the diagram, because this stakeholder does not use the system.

## UML-2: Class diagram

```mermaid
classDiagram
    direction TB

    class Ticket {
        -Long id
        -String title
        -String description
        -String requesterId
        -String assigneeId
        -String resolutionNote
        -int reopenCount
        -long version
        -Instant createdAt
        -Instant updatedAt
        -Instant firstClassifiedAt
        -Instant resolutionDeadline
        -Instant firstResponseDeadline
        -Instant firstResponseAt
        -Instant escalatedAt
        -Instant resolvedAt
        -Instant reopenedAt
        -Instant onHoldSince
        -Duration pausedTime
        -Instant segmentStart
        -SlaState frozenState
        +create(title, description, requesterId, now) Ticket$
        +classify(category, priority, now, slaPolicy)
        +assignTo(technicianId, actor, now)
        +startWork(actor, now)
        +hold(reason, actor, now, policy)
        +resume(actor, now, policy)
        +resolve(note, actor, now)
        +reopen(actor, now, calendar, policy)
        +close(actor, supervisor, reason, now)
        +closeIfExpired(now, calendar)
        +escalateIfOverdue(now, policy)
        +addMissingFirstResponseDeadline(policy)
        +isFirstResponseLate(now) Boolean
    }

    class StatusChange {
        -TicketStatus oldStatus
        -TicketStatus newStatus
        -String changedBy
        -Instant changedAt
        -String reason
    }

    class SlaPolicy {
        +firstResponseDeadline(priority, createdAt) Instant
        +deadlineAfterClassification(ticket, newPriority, now) Instant
        +stateOf(ticket, now) SlaState
        +countedTime(priority, start, end) Duration
    }

    class WorkingHoursCalendar {
        +addWorkingTime(start, duration) Instant
        +reopeningCutoff(resolvedAt) Instant
        +workingTimeBetween(start, end) Duration
    }

    class TicketStatus {
        <<enumeration>>
        NEW
        ASSIGNED
        IN_PROGRESS
        ON_HOLD
        RESOLVED
        REOPENED
        CLOSED
    }

    class TicketPriority {
        <<enumeration>>
        LOW
        MEDIUM
        HIGH
        CRITICAL
    }

    class TicketCategory {
        <<enumeration>>
        ACCOUNT
        NETWORK
        HARDWARE
        SOFTWARE
        OTHER
    }

    class SlaState {
        <<enumeration>>
        ON_TRACK
        AT_RISK
        BREACHED
    }

    class UserRole {
        <<enumeration>>
        REQUESTER
        TECHNICIAN
        SUPERVISOR
        +canManageTickets() boolean
    }

    Ticket "1" *-- "0..*" StatusChange : history
    Ticket "0..*" --> "1" TicketStatus : status
    Ticket "0..*" --> "0..1" TicketPriority : priority
    Ticket "0..*" --> "0..1" TicketCategory : category
    SlaPolicy ..> Ticket : reads
    Ticket ..> WorkingHoursCalendar : reopening window
    SlaPolicy ..> SlaState : returns
    SlaPolicy --> "1" WorkingHoursCalendar : uses
```

**Rules.** A ticket has no priority and no category until it is classified, so both are `0..1` (REQ-04). There is only one `assigneeId`, so a ticket cannot have two technicians (REQ-02). `StatusChange` belongs to one ticket and stores the history (REQ-14). `version` is used to find simultaneous changes (REQ-15). `SlaPolicy` calculates the deadlines from DT-2. The resolution time starts at `firstClassifiedAt`, or at `reopenedAt` after a reopening. `firstClassifiedAt` is written only once. When the priority is raised, the new time counts from the moment of the change. Raising never moves the deadline later and lowering never moves it earlier (REQ-03). The policy uses the calendar, and `WorkingHoursCalendar` counts the working hours and business days (REQ-03, REQ-06, REQ-08, REQ-09, REQ-12). `startWork` is also used after `REOPENED`, and `resume` is used after `ON_HOLD`.

The dashboard summary (REQ-07) only reads tickets and is not saved, and the closing job (REQ-11) belongs to the service layer, so they are not in this domain diagram.

Users are not stored in version 1.0. A user is only an ID and a `UserRole` that come with the request, so `UserRole` has no line to `Ticket`.

**Notes.** The first assignment sets `firstResponseAt` (REQ-08). T7 and T8 use the same inclusive reopening cutoff. T9 and T10 accept an already reopened ticket.

**Pause (REQ-10), split between two issues:**

| Issue | Adds |
|---|---|
| #6 | `WorkingHoursCalendar` and `SlaPolicy`, with the calculations `workingTimeBetween` and `countedTime`. It knows nothing about pauses |
| #8 | `onHoldSince`, `pausedTime`, `hold` and `resume`. Split at priority changes. Count each segment once, preserve risk during the hold and use the accumulated credit on resume |

## UML-3: Sequence diagram, normal flow

These are steps 1 to 5 of scenario SC-1 in the SRS, from creation to resolution. Step 6, closing, is in UML-5.

```mermaid
sequenceDiagram
    autonumber
    actor R as Requester
    actor T as Technician
    participant C as TicketController
    participant S as TicketService
    participant K as Clock
    participant D as Ticket
    participant DB as TicketRepository

    Note over R,DB: Create (REQ-01)
    R->>C: create ticket (title, description, requesterId)
    C->>S: createTicket(...)
    S->>K: instant()
    K-->>S: now
    S->>D: create(..., now)
    D-->>S: ticket with status NEW
    S->>DB: save(ticket)
    C-->>R: 201 Created, NEW

    Note over T,DB: Classify (REQ-04)
    T->>C: classify (HARDWARE, HIGH, version)
    C->>S: classifyTicket(...)
    S->>S: check role
    S->>DB: findById(id)
    DB-->>S: ticket
    S->>S: check version
    S->>K: instant()
    K-->>S: now
    S->>D: classify(HARDWARE, HIGH, now, slaPolicy)
    S->>DB: save(ticket)
    C-->>T: 200 OK, classified

    Note over T,DB: Take (REQ-02)
    T->>C: assign to myself (version)
    C->>S: assignTicket(...)
    S->>DB: findById(id)
    DB-->>S: ticket
    S->>S: check role, version, no other assignee
    S->>K: instant()
    K-->>S: now
    S->>D: assignTo(technicianId, actor, now)
    D->>D: add history entry
    S->>DB: save(ticket)
    C-->>T: 200 OK, ASSIGNED

    Note over T,DB: Work and resolve (REQ-05)
    T->>C: start work (version)
    C->>S: startWork(...)
    S->>DB: findById(id)
    DB-->>S: ticket
    S->>S: check assignee
    S->>K: instant()
    K-->>S: now
    S->>D: startWork(actor, now)
    D->>D: check status and classification, add history entry
    S->>DB: save(ticket)
    C-->>T: 200 OK, IN_PROGRESS
    T->>C: resolve (note "Lamp replaced and tested")
    C->>S: resolveTicket(...)
    S->>DB: findById(id)
    DB-->>S: ticket
    S->>S: check assignee
    S->>K: instant()
    K-->>S: now
    S->>D: resolve(note, actor, now)
    D->>D: check status and note, add history entry
    S->>DB: save(ticket)
    C-->>T: 200 OK, RESOLVED
```

**Rules.** The controller has no business rules. The service checks the role, and the ticket checks its own rules. The time always comes from the `Clock` (AD-2). Every status change adds one history entry, which is saved together with the ticket (REQ-14). The deadline is calculated by `SlaPolicy` and is not drawn here.

## UML-4: Sequence diagram, failure flow

This shows scenario SC-2 of the SRS (#9). The owner tries to reopen a ticket after the window has ended. The other branches show an unknown ticket (404) and the remaining results of decision table DT-3.

```mermaid
sequenceDiagram
    autonumber
    actor R as Requester
    participant C as TicketController
    participant S as TicketService
    participant K as Clock
    participant D as Ticket
    participant W as WorkingHoursCalendar
    participant DB as TicketRepository

    R->>C: reopen ticket
    C->>S: reopen(id, version, userId, role)
    S->>DB: findById(id)
    alt ticket does not exist
        DB-->>S: nothing found
        S-->>C: not found
        C-->>R: 404 Not Found
    else caller is not the owner
        DB-->>S: ticket
        S-->>C: not allowed
        C-->>R: 403 Forbidden
    else version is missing or stale
        DB-->>S: ticket
        S-->>C: wrong version
        C-->>R: 400 Bad Request or 409 Conflict
    else caller is the owner and the version is current
        DB-->>S: ticket
        S->>K: instant()
        K-->>S: now
        S->>D: reopen(userId, now, calendar, policy)
        alt status is not RESOLVED
            D-->>S: wrong state
            S-->>C: wrong state
            C-->>R: 409 Conflict
        else status is RESOLVED
            D->>W: reopeningCutoff(resolvedAt)
            W-->>D: end of window
            alt now is after the end of the window
                D-->>S: window ended
                S-->>C: window ended
                C-->>R: 409 Conflict, open a new ticket
            else already reopened 2 times
                D-->>S: limit reached
                S-->>C: limit reached
                C-->>R: 409 Conflict, open a new ticket
            else allowed
                D-->>S: status REOPENED, count + 1, new deadline, history entry
                S->>DB: save(ticket)
                S-->>C: reopened ticket
                C-->>R: 200 OK, REOPENED
            end
        end
    end
```

**Rules.** The checks run in the same order as in DT-3 (REQ-06). The service checks the owner and the version, and the ticket checks its own status, window and count. In every failure branch nothing is changed and `save` is not called. Exactly at the end of the window reopening is still allowed, because only a later time is rejected.

## UML-5: State diagram

```mermaid
stateDiagram-v2
    direction TB
    [*] --> NEW : ticket created
    NEW --> ASSIGNED : T1 take or assign
    ASSIGNED --> IN_PROGRESS : T2 start work [classified]
    IN_PROGRESS --> ON_HOLD : T3 pause [reason]
    ON_HOLD --> IN_PROGRESS : T4 continue
    IN_PROGRESS --> RESOLVED : T5 resolve [note 15–2000 characters]
    RESOLVED --> CLOSED : T6 owner confirms or supervisor gives reason
    RESOLVED --> CLOSED : T7 after cutoff within 10 minutes
    RESOLVED --> REOPENED : T8 reopen [in window, count below 2]
    REOPENED --> IN_PROGRESS : T9 start work
    REOPENED --> RESOLVED : T10 resolve [note 15–2000 characters]
    CLOSED --> [*]
```

**Rules.** T1 to T10 are the rows of decision table DT-1, which also says who may do each transition (REQ-05). A transition that is not in the diagram is rejected with 409. `CLOSED` has no way back, so a closed ticket can never be reopened (REQ-06). The resolution time stops in `ON_HOLD` (REQ-10) and in `RESOLVED`. T7 is done by the closing job (REQ-11).

Classification is not a state. A ticket can be classified in every state except `CLOSED` (REQ-04).

## Links between diagrams and requirements

| Requirement | Diagrams |
|---|---|
| REQ-01 Ticket creation | UML-1, UML-2, UML-3, UML-5 |
| REQ-02 Assignment | UML-1, UML-2, UML-3, UML-5 |
| REQ-03 Resolution deadline | UML-2 |
| REQ-04 Classification | UML-1, UML-2, UML-3 |
| REQ-05 Status transitions | UML-1, UML-2, UML-3, UML-5 |
| REQ-06 Reopening limits | UML-1, UML-2, UML-4, UML-5 |
| REQ-07 Dashboard | UML-1 |
| REQ-08 First response target | UML-2 |
| REQ-09 Working hours | UML-2, UML-4 |
| REQ-10 Pause on hold | UML-2, UML-5 |
| REQ-11 Automatic closing | UML-1, UML-5 |
| REQ-12 At risk state | UML-2 |
| REQ-13 Viewing tickets | UML-1 |
| REQ-14 Status history | UML-1, UML-2, UML-3, UML-4 |
| REQ-15 Simultaneous changes | UML-2, UML-3 |
| REQ-16 Escalation | UML-1, UML-2 |
