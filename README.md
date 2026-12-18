# IT Help Desk and Service Request Workflow

Semester project for Topic 4: an IT help desk and service request workflow for a simulated University IT Unit.

**Team:** Cemil Koca, Okay Sezer, Recep Göktuğ Avcı
**Method:** Kanban with XP engineering practices (TDD, CI, peer code review, collective ownership)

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
docs/             Proposal, Kanban policies and evidence logs
```

## Quick start

### Prerequisites

- JDK 21 and Maven 3.9+ (for local runs)
- Docker with Compose v2 (for containerised runs)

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

```bash
cp -n .env.example .env   # optional, preserves an existing .env
docker compose up --build --wait
```

Stop any local Maven server using the same port first. The container connects to `db:5432` even when the host uses another database port. Set `APP_PORT` to change the published application port (default 8080).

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

To verify classification, replace `<id>` below and repeat the GET. Both responses should contain `HARDWARE` and `HIGH`. Omitting the role header should return 403.

```bash
curl -i -X PATCH -H 'Content-Type: application/json' -H 'X-User-Role: TECHNICIAN' \
  -d '{"category":"HARDWARE","priority":"HIGH"}' \
  'http://localhost:8080/api/tickets/<id>/classify'
```

Stop the local Maven process with Ctrl+C if running. Use `docker compose down` to remove containers and retain the database volume.

## Documentation

| Document | Purpose |
|---|---|
| [docs/proposal.md](docs/proposal.md) | Project proposal, scope, stakeholders, risks |
| [docs/kanban-policies.md](docs/kanban-policies.md) | Workflow, WIP limits, Git/review policy, Definition of Done |
| [docs/change-log.md](docs/change-log.md) | Requirement and scope changes |
| [docs/defect-log.md](docs/defect-log.md) | Defects found and their resolution |
| [docs/tdd-evidence.md](docs/tdd-evidence.md) | Red-green-refactor evidence |
| [docs/traceability-matrix.md](docs/traceability-matrix.md) | Requirement → design → code → test links |
| [docs/evidence-index.md](docs/evidence-index.md) | Index of process and delivery evidence |

## Contributing

All changes go through a short-lived feature branch and a pull request to `main` with at least one peer approval and green CI. See [docs/kanban-policies.md](docs/kanban-policies.md).
