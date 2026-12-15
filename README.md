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

The application needs a PostgreSQL instance. The simplest option is to start only the database from Compose:

```bash
docker compose up -d db
mvn spring-boot:run
```

Connection settings are read from environment variables (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`); defaults point to `localhost:5432/helpdesk` with user/password `helpdesk`. See `.env.example`.

### Run with Docker Compose

```bash
cp .env.example .env      # optional: adjust values
docker compose up --build
```

This starts `postgres:16-alpine` and the application. The app waits for the database healthcheck and exposes port `8080`.

### Verify

```bash
curl http://localhost:8080/health
# {"status":"UP","service":"it-helpdesk"}
```

Stop and remove containers with `docker compose down` (add `-v` to also drop the database volume).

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
