# IT Help Desk and Service Request Workflow

Semester project for Topic 4: an IT help desk and service request workflow for a simulated University IT Unit.

**Team:** Cemil Koca, Okay Sezer, Recep Göktuğ Avcı
**Method:** Kanban with XP engineering practices (TDD, CI, peer code review, collective ownership)

## What the system does

- **Tickets.** A requester creates a ticket. The ticket keeps its status history.
- **Classification and assignment.** Staff set the category and the priority. Each ticket has one responsible technician.
- **Lifecycle with rules.** Only allowed roles can change the status. A ticket needs a resolution note, can wait on hold and can be reopened at most 2 times.
- **Deadlines.** The system calculates the first response and resolution deadlines, in working hours for most priorities. The time stops on hold.
- **Escalation.** An overdue `HIGH` or `CRITICAL` ticket is escalated once and shown to the supervisor.
- **Dashboard.** Technicians and the supervisor see the numbers and the urgent tickets on a web page. All other actions use the REST API.

The client is simulated, there is no real login, and all data is synthetic. The limits are in the [SRS](docs/srs.md).

## Tech stack

| Concern | Tool |
|---|---|
| Language / runtime | Java 21 |
| Framework | Spring Boot 3.3.x (Web, Data JPA, Validation) |
| Database | PostgreSQL 16 (runtime), H2 in-memory (tests) |
| Build & tests | Maven, JUnit 5, JaCoCo |
| CI | GitHub Actions (`.github/workflows/ci.yml`) |
| Packaging | Docker (multi-stage), Docker Compose |

## Project layout

```
src/main/java/com/uni/helpdesk/
├── config/       Spring configuration (e.g. controlled clock)
├── controller/   REST controllers
├── domain/       Entities, enums and business rules
├── dto/          Request/response objects
├── repository/   Spring Data JPA repositories
└── service/      Use-case orchestration
docs/             Requirements, UML, process and evidence documents
tools/            Load check for the non-functional requirements
```

## Quick start

### Prerequisites

- JDK 21 and Maven 3.9+ (for local runs)
- Docker with the `docker compose` plugin and support for `up --build --wait` (for containerised runs). See the [reported Compose 5.8.1 setup](docs/evidence-index.md#independent-setup-for-nfr-06-38) for the participant's environment; this is not a claim that every plugin version has been tested.

### Run the tests

```bash
mvn test            # compile + JUnit 5 tests + JaCoCo report
mvn clean verify    # same pipeline CI runs
```

Reports:

- Test results: `target/surefire-reports/`
- Coverage: `target/site/jacoco/index.html` (XML at `target/site/jacoco/jacoco.xml`)

### Run locally

Spring Boot on the host connects to `localhost:5432/helpdesk` by default. The default user and password are both `helpdesk`. PostgreSQL is published only on the loopback interface.

If port 5432 is busy, set the host port **before starting either process**. Choose the command for your shell.

| Shell | Command |
|---|---|
| Bash, Git Bash or Zsh | `export DB_PORT=15432` |
| PowerShell | `$env:DB_PORT = "15432"` |

From the repository root in the same terminal, start PostgreSQL, wait for its health check and launch Spring Boot.

```bash
docker compose up -d --wait db
mvn spring-boot:run
```

The override changes the published host port and the port used by local Maven. The application container still connects to `db:5432`. Use `SERVER_PORT` to change the local application port.

Compose reads `.env` automatically. Maven inherits the shell environment. If you customize `.env`, set the same `DB_PORT`, `DB_NAME`, `DB_USER` and `DB_PASSWORD` in your terminal. Keep `DB_HOST=localhost` for local Maven. The database image sets its initial credentials only on an empty volume. For an existing volume, use its original credentials.

### Run with Docker Compose

Start Docker Desktop (or your Docker daemon) before running these commands. Run them from the repository root. On a first build, base images and Maven dependencies must be downloaded; allow for this when measuring setup time.

Optionally create `.env` to customize the defaults. These commands preserve an existing file:

| Shell | Command |
|---|---|
| Bash, Git Bash or Zsh | `cp -n .env.example .env` |
| PowerShell | `if (-not (Test-Path -LiteralPath .env)) { Copy-Item -LiteralPath .env.example -Destination .env }` |

Then, in the same terminal:

```bash
docker compose up --build --wait
```

Stop any local Maven server using the same port first. The container connects to `db:5432` even when the host uses another database port. Set `APP_PORT` to change the published application port (default 8080).

#### Troubleshooting startup

- **Cannot connect to the Docker daemon:** start Docker Desktop or your Docker daemon, wait until it is ready, then retry.
- **PostgreSQL host port 5432 is unavailable:** this can also appear on Windows as a socket access-permissions error. Choose an available host port, for example 15432, using the command for your shell below, then rerun `docker compose up --build --wait` in the same terminal. This changes only the database's host port; the app container still connects to `db:5432`. The error alone does not establish why the port is unavailable.

| Shell | Alternative database host port |
|---|---|
| Bash, Git Bash or Zsh | `export DB_PORT=15432` |
| PowerShell | `$env:DB_PORT = "15432"` |

### Verify

```bash
curl http://localhost:8080/health
# {"status":"UP","service":"it-helpdesk"}
```

To check persistence, create a synthetic ticket and retrieve it using the returned ID. Adjust the port if you changed it.

```bash
curl -i -H 'Content-Type: application/json' \
  -d '{"title":"Lab printer","description":"No output","requesterId":"demo-01"}' \
  http://localhost:8080/api/tickets
# Expect 201 and status NEW. Replace <id> with the returned number.
curl -i 'http://localhost:8080/api/tickets/<id>'
# Expect 200 and the same ticket.
```

To verify classification, replace `<id>` below and repeat the GET. A new ticket has version 0, otherwise use the `version` from the last response. Both responses should contain `HARDWARE` and `HIGH`. An old version returns 409, a missing version returns 400. Omitting the role header should return 403.

```bash
curl -i -X PATCH -H 'Content-Type: application/json' -H 'X-User-Role: TECHNICIAN' \
  -d '{"category":"HARDWARE","priority":"HIGH","version":0}' \
  'http://localhost:8080/api/tickets/<id>/classify'
```

To start work on this classified ticket, use the current integer version from each response. Replace the example ID and versions if they differ. The assigned technician or a supervisor can start work. Assignment may precede classification, but starting an unclassified ticket returns 409.

```bash
ticket_url=http://localhost:8080/api/tickets/1
curl -i -X PATCH "$ticket_url/assign" -H 'Content-Type: application/json' \
  -H 'X-User-Id: tech-a' -H 'X-User-Role: TECHNICIAN' \
  -d '{"technicianId":"tech-a","version":1}'
# Expect ASSIGNED. Use the returned version for the next request.
curl -i -X PATCH "$ticket_url/start" -H 'Content-Type: application/json' \
  -H 'X-User-Id: tech-a' -H 'X-User-Role: TECHNICIAN' \
  -d '{"version":2}'
# Expect 200 and IN_PROGRESS. Check that the resolution deadline is unchanged.
curl -i "$ticket_url"
```

Stop the local Maven process with Ctrl+C if running. Use `docker compose down` to remove containers and retain the database volume.

### Ticket lifecycle

Use the latest integer `version` in each PATCH body, plus the same caller headers as above. Read back the ticket after a 409 before deciding whether to retry. The example IDs and versions below assume the previous steps succeeded without other writes.

| PATCH suffix under `/api/tickets/{id}` | Example JSON body | Result |
|---|---|---|
| `/hold` | `{"version":3,"reason":"Waiting for a replacement"}` | ON_HOLD, SLA state frozen |
| `/resume` | `{"version":4}` | IN_PROGRESS, pause credit applied |
| `/resolve` | `{"version":5,"resolutionNote":"Installed and tested the replacement"}` | RESOLVED, 15–2,000 characters after trimming |
| `/close` | `{"version":6}` | CLOSED when sent by the owner with role REQUESTER and ID demo-01 |
| `/reopen` (instead of `/close`) | `{"version":6}` | REOPENED when sent by the owner with role REQUESTER and ID demo-01 |

The assignee or a supervisor can hold, resume or resolve. A supervisor closing a resolved ticket must include a nonblank `reason`. Inspect `GET /api/tickets/{id}/history` for ordered transitions, actors and reasons. Classification and reassignment do not add status changes. No historical entries are fabricated for rows created before this feature.

The closing job runs each minute by default. It closes RESOLVED tickets strictly after three weekdays at the same Istanbul time. The test profile disables scheduling and calls the job directly. Until the ticket closes at this cutoff, the owner can reopen it, at most 2 times. A reopened ticket keeps its technician and gets a new resolution deadline. After the cutoff or the second reopening the request returns 409, and the user has to open a new ticket.

### Deploy or roll back a packaged image

After a successful push build on `main`, the CI run provides an image artifact named for the Maven project version and full Git commit. Download and unzip the artifact from that run. On a Docker host compatible with the CI runner architecture (Linux/amd64), load the archive and copy the exact tag printed by Docker.

```bash
docker load --input it-helpdesk.tar.gz
export HELPDESK_IMAGE='it-helpdesk:<version>-<full-commit>'
docker compose -f docker-compose.yml -f compose.release.yml up -d --no-build --wait
```

Use the health, create and read checks above against this deployment. Record the tag, CI run, health response and synthetic ticket ID. Keep a copy of each release archive before CI artifact retention expires.

For a rollback exercise, start with a known working image and record a synthetic ticket ID. Keep that image loaded. In the same Compose project and directory, deploy the candidate, record the failed deployment check and label it as an exercise if simulated. Restore `HELPDESK_IMAGE` to the exact previous tag and run the same Compose command. Verify health and retrieve the original ticket by ID. Replacing the app container preserves the PostgreSQL named volume. Application rollback requires a database schema compatible with the previous version. Back up the database before a schema-changing deployment.


### Dashboard

Open `http://localhost:8080/` and choose the role technician or supervisor. The page shows the number of tickets and the list of critical and breached tickets. Breached critical tickets are red, and tickets on hold are marked. The column "Escalated" shows when a ticket was escalated. The escalation job runs every minute. There is no real login, so the role is only a choice on the page.

The page reads this endpoint, which returns 403 for requesters and for a missing role:

```bash
curl -i -H 'X-User-Role: SUPERVISOR' http://localhost:8080/api/dashboard/summary
```

## Documentation

| Document | Purpose |
|---|---|
| [docs/final-report.md](docs/final-report.md) | Final report: scope, decisions, results, limits and what we learned |
| [docs/proposal.md](docs/proposal.md) | Project proposal, scope, stakeholders, risks |
| [docs/elicitation.md](docs/elicitation.md) | Client interview, workflow analysis and client decisions |
| [docs/srs.md](docs/srs.md) | Software requirements specification: requirements, decision tables, scenarios |
| [docs/uml-models.md](docs/uml-models.md) | Use case, class, sequence and state diagrams |
| [docs/kanban-policies.md](docs/kanban-policies.md) | Workflow, WIP limits, Git/review policy, Definition of Done |
| [docs/risk-register.md](docs/risk-register.md) | Risks from the proposal and what happened |
| [docs/change-log.md](docs/change-log.md) | Requirement and scope changes |
| [docs/defect-log.md](docs/defect-log.md) | Defects found and their resolution |
| [docs/issue-8-independent-review.md](docs/issue-8-independent-review.md) | Independent requirement review of the ticket lifecycle |
| [docs/tdd-evidence.md](docs/tdd-evidence.md) | Red-green-refactor evidence |
| [docs/traceability-matrix.md](docs/traceability-matrix.md) | Requirement → design → code → test links |
| [docs/dependencies.md](docs/dependencies.md) | External software and licenses |
| [docs/evidence-index.md](docs/evidence-index.md) | Index of process and delivery evidence |

## Contributing

All changes go through a short-lived feature branch and a pull request to `main` with at least one peer approval and green CI. See [docs/kanban-policies.md](docs/kanban-policies.md).
