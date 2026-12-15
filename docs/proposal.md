# Project Proposal — IT Help Desk and Service Request Workflow

| Item | Value |
|---|---|
| Topic | Topic 4 — IT Help Desk and Service Request Workflow |
| Client | Simulated University IT Unit |
| Method | Kanban with XP engineering practices |
| Document status | Draft v0.1 |

## 1. Team and Responsibilities

| Member | Lead role | Shared technical responsibilities |
|---|---|---|
| Cemil Koca | DevOps, CI/CD & Release Lead | Requirements, TDD, implementation, peer code review |
| Okay Sezer | Requirements, UML & QA Lead | Requirements, TDD, implementation, peer code review |
| Recep Göktuğ Avcı | Kanban Flow, Process & Stakeholder Lead | Requirements, TDD, implementation, peer code review |

Lead roles define who is accountable for keeping an area healthy (pipeline, requirement quality, board flow); they do not partition the code. All three members elicit and refine requirements, write tests before production code, implement features, and review each other's pull requests. Code is collectively owned.

## 2. Method Selection

**Kanban** is selected as the process framework, combined with **XP engineering practices**.

Justification:

- **Team size.** With three members, Scrum's role set and ceremonies (Product Owner, Scrum Master, sprint planning, review, retrospective) would consume a disproportionate share of capacity. Kanban adds no mandatory roles and lets the team start from its current way of working.
- **Nature of the domain.** A help desk is itself a flow system: tickets arrive continuously, are classified, assigned, worked, and closed. Managing the project as a flow of small work items mirrors the domain and makes WIP, cycle time and blocking visible in the same vocabulary as the product.
- **Compressed delivery window.** Continuous pull with explicit WIP limits favours finishing over starting, which reduces the risk of ending the semester with many partially done features.
- **Changing requirements.** Requirements come from a simulated client and are expected to evolve after feedback sessions. Kanban allows re-prioritising the `Ready` column at any time without breaking a sprint commitment.

XP practices close the gap Kanban leaves on engineering quality:

| XP practice | How it is applied |
|---|---|
| Test-Driven Development | Business rules are implemented red → green → refactor; evidence in `docs/tdd-evidence.md` |
| Continuous Integration | Every push and PR to `main` runs `mvn clean verify` on GitHub Actions |
| Peer code review | Mandatory PR with at least one approval from another member |
| Collective ownership | Any member may change any part of the code base, subject to review |
| Small releases | `main` is kept releasable; the Docker image can be built from any `main` commit |

## 3. Simulated Client Profile

| Attribute | Description |
|---|---|
| Organisation | University IT Unit (simulated) |
| Role | Central unit providing end-user support for staff and students: accounts, network, lab and classroom equipment, software installation |
| Goals | Make every request traceable from submission to closure; route requests to the right technician quickly; meet published response/resolution targets; obtain an objective view of backlog and SLA compliance |
| Operating context | Requests currently arrive by e-mail, phone and walk-in; tracking is partly in spreadsheets. Workload peaks at semester start and exam periods. Small technician team, one supervisor. Office hours operation |
| Client representative | Simulated IT Unit Supervisor (role-played; see §7) |

**Feedback cadence.** A client review is held twice weekly (every 3–4 days within the compressed Dec 16 – Jan 1 delivery window, or whenever a meaningful set of items reaches `Done`). Each session demonstrates working software from `main`, collects feedback, and records any requirement change in `docs/change-log.md`.

**Independent requirement review.** Before implementation of each core capability begins, its requirements and acceptance criteria are reviewed by a party outside the team — an external role-player, a peer team, or the course instructor. Findings (ambiguity, missing rules, untestable statements) are recorded and resolved before the item enters `Ready`.

## 4. Problem Statement and Expected Value

**Problem.** The IT Unit cannot reliably answer basic operational questions: *Which requests are open? Who owns them? Which ones are about to breach their deadline?* Requests are lost between channels, ownership is unclear, closed issues are silently reopened by e-mail, and response-time commitments are not measured.

**Expected value.**

- A single record per request with a controlled lifecycle and an audit of status changes.
- Clear ownership through explicit assignment.
- Consistent classification (category, priority) that drives SLA deadlines.
- Early visibility of at-risk and breached tickets on a basic dashboard.
- Data that the supervisor can use to discuss staffing and priorities.

**System boundary and interfaces.**

| Inside the system | Outside the system |
|---|---|
| Ticket records, classification, assignment, status lifecycle, SLA computation, dashboard aggregates | Identity provider / SSO, e-mail and SMS gateways, asset/inventory database, remote diagnostic tools |

| Interface | Type | Notes |
|---|---|---|
| REST API (JSON over HTTP) | Provided | Primary interface for clients and tests |
| PostgreSQL | Required | Persistent storage |
| Clock | Required (internal port) | Injected `java.time.Clock` so SLA logic can be tested with a controlled time |
| User identity | Assumed | Caller role is passed explicitly in the MVP; no external authentication |

## 5. Feasibility Assessment

| Dimension | Assessment | Verdict |
|---|---|---|
| Technology | Java 21, Spring Boot, PostgreSQL and Docker are mature and well documented. No novel technology is required | Feasible |
| Team capability | All members have Java and Git experience from earlier courses. Spring Boot and Docker experience is uneven; mitigated by pairing and shared examples in the repository | Feasible with mitigation |
| Data | No real university data is used. Synthetic tickets, users and categories are generated for tests and demos, avoiding privacy concerns | Feasible |
| Infrastructure | Free GitHub tooling (repository, Projects, Actions) and local Docker are sufficient. No cloud hosting is required | Feasible |
| Time | The delivery window is compressed. Scope is bounded to five core capabilities; everything else is explicitly deferred (§6). WIP limits protect against parallel half-finished work | Feasible only with strict scope control |
| External systems | SSO/AD, e-mail/SMS and diagnostic tools are outside the boundary and are not integrated. Roles are simulated | Feasible by exclusion |

## 6. Bounded MVP

### Core capabilities

| ID | Capability | Summary |
|---|---|---|
| C1 | Ticket creation | A requester submits a ticket with title, description and requester identity; the system records creation time and sets status `NEW` |
| C2 | Classification | A technician sets category (e.g. Account, Network, Hardware, Software) and priority (Low, Medium, High, Critical) |
| C3 | Assignment | A supervisor or technician assigns a ticket to a technician; an assigned ticket has exactly one owner |
| C4 | Role-based status transitions | Lifecycle `NEW → ASSIGNED → IN_PROGRESS → RESOLVED → CLOSED`, with `ON_HOLD` and `REOPENED`. Only permitted roles may perform each transition. Resolution requires a resolution note. A requester may reopen a resolved ticket within a defined window; closed tickets cannot be reopened |
| C5 | SLA tracking and dashboard | Resolution deadline derived from priority, computed against an injectable clock. Tickets flagged as at-risk or breached. A basic dashboard reports counts by status, priority and SLA state |

### Explicitly deferred

- Automatic machine diagnosis or remote troubleshooting
- External e-mail / SMS notifications
- SSO / Active Directory integration (roles are simulated)
- Live chat with requesters
- Knowledge base, asset management, file attachments

## 7. Stakeholders

| Role | Uses the system? | Goals | Potential conflicts | Decision authority | Contact arrangement |
|---|---|---|---|---|---|
| Requester (student / staff) | Yes | Submit issues easily; know status; get fast resolution; reopen if not fixed | Wants every ticket treated as urgent; may want unlimited reopening | None over requirements; provides usability feedback | Represented by team members and peer testers during demos |
| IT Support Technician | Yes — primary operator | Clear queue; unambiguous ownership; minimal data entry; fair workload | Prefers fewer mandatory fields vs. supervisor's need for data; resists strict SLA pressure | Proposes classification and workflow details | Role-played during twice-weekly reviews |
| IT Unit Supervisor | Yes | Accurate SLA reporting; control over assignment and priorities; accountability | Tighter SLA targets than technicians consider realistic; more reporting fields | Final authority on scope, priorities and SLA targets (client representative) | Twice-weekly client review; ad-hoc questions via the stakeholder lead |
| Department / Lab Coordinator | No — affected non-user | Labs and classrooms working before scheduled sessions; predictable response for teaching-critical issues | Wants teaching-critical issues to override other priorities, competing with requester fairness | Advisory; may request priority rules through the supervisor | Consulted once during requirement elicitation and at the final review |

Conflicts are escalated to the IT Unit Supervisor role; resolutions are recorded in `docs/change-log.md`.

## 8. Initial Risk Register

Likelihood and impact are rated Low / Medium / High.

| ID | Risk | Owner | Likelihood | Impact | Mitigation |
|---|---|---|---|---|---|
| R1 | Scope creep from deferred features (notifications, SSO) | Recep Göktuğ Avcı | High | High | Deferred list in proposal; any addition requires a change-log entry and supervisor approval |
| R2 | Compressed timeline causes unfinished work at deadline | Recep Göktuğ Avcı | Medium | High | WIP limits; small work items; twice-weekly flow review of item age |
| R3 | Ambiguous status-transition and reopen rules lead to rework | Okay Sezer | Medium | High | State-transition table reviewed independently before implementation; rules expressed as tests |
| R4 | Time-dependent SLA logic is untestable or flaky | Okay Sezer | Medium | Medium | Inject `java.time.Clock`; use fixed clocks in tests |
| R5 | CI pipeline broken or slow, blocking merges | Cemil Koca | Low | High | Simple single-job pipeline; Maven cache; fix-forward priority when red |
| R6 | Environment differences between members' machines | Cemil Koca | Medium | Medium | Docker Compose for runtime; Java version pinned in CI and Dockerfile |
| R7 | Uneven Spring Boot experience slows some members | All | Medium | Medium | Pairing on first items of each layer; reviewers explain requested changes |
| R8 | Simulated client unavailable or inconsistent | Recep Göktuğ Avcı | Low | Medium | Fixed review cadence; instructor or peer team as fallback reviewer |

## 9. Tech Stack and Toolchain Integration

| Tool | Purpose | Integration |
|---|---|---|
| GitHub (repository) | Version control, pull requests, code review | Single source of truth; `main` protected; every change arrives through a PR |
| GitHub Projects (Kanban board) | Visualise workflow, enforce WIP limits | Each card is an issue; branch names and PR titles reference the issue ID; linked PRs move cards to `Review` and merging closes the issue (`Done`) |
| GitHub Actions | Continuous Integration | Runs on every push and PR to `main`; a green check is required before merge; Surefire and JaCoCo reports are uploaded as artifacts |
| Maven | Build and dependency management | Single command `mvn clean verify` used locally and in CI, guaranteeing the same pipeline |
| JUnit 5 | Unit and integration tests | Executed by Maven Surefire; failing tests fail the build |
| JaCoCo | Coverage measurement | Report generated on `mvn test`/`verify`; artifact used as evidence in reviews |
| Docker / Docker Compose | Reproducible packaging and runtime | Multi-stage build produces the runtime image from source; Compose starts PostgreSQL and the app with healthchecks |

Flow: *issue on board → feature branch → commits with tests → PR → CI (Maven + JUnit 5 + JaCoCo) → peer review → merge to `main` → Docker image buildable from `main`.*

## 10. Initial Requirements Sketch

### Candidate requirements

| ID | Requirement |
|---|---|
| REQ-01 | The system shall allow a requester to create a ticket with a non-empty title and description; the new ticket shall have status `NEW` and a recorded creation timestamp. |
| REQ-02 | The system shall allow only a user with the Technician or Supervisor role to assign a ticket to a technician; a ticket shall have at most one assignee at a time. |
| REQ-03 | The system shall compute a resolution deadline from the ticket priority at classification time and shall mark the ticket as breached when the current time passes the deadline before the ticket is resolved. |

### Preliminary scenario — Lab projector failure

1. A lab coordinator reports, through a requester account, that the projector in Lab B-104 does not turn on before a 14:00 lecture.
2. The ticket is created with status `NEW`.
3. A technician classifies it as *Hardware* with priority *High*; the system computes the resolution deadline.
4. The supervisor assigns the ticket to a technician; status becomes `ASSIGNED`.
5. The technician starts work (`IN_PROGRESS`), replaces the lamp, and resolves the ticket with a resolution note (`RESOLVED`).
6. The requester confirms, or the ticket closes automatically after the reopen window (`CLOSED`).
7. The supervisor's dashboard shows the ticket as resolved within SLA.

### Example testable rule

> **Rule:** A ticket in status `RESOLVED` can be moved to `REOPENED` by its requester only within 7 days of resolution. A `CLOSED` ticket cannot be reopened.

Acceptance tests (with a fixed clock):

- Given a ticket resolved at 2026-03-01T10:00Z and a clock at 2026-03-05T10:00Z, when the requester reopens it, then status is `REOPENED`.
- Given the same ticket and a clock at 2026-03-09T10:00Z, when the requester reopens it, then the request is rejected and status remains `RESOLVED`.
- Given a ticket in status `CLOSED`, when anyone attempts to reopen it, then the request is rejected.
