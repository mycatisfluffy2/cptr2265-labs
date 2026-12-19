# Notes & Logs — Java Finance Workspace | Final Capstone

CPTR 2265 Software Engineering — final release of the Notes & Logs application from the midterm, Lab 12 and Lab 15.

The original Lab 15 Java Swing desktop application combines a calculator, calculation history and editable notes. Lab 15 also provides a Java HTTP API and PostgreSQL-backed calculation history for the containerized service. Both entry points remain available; the Swing window is not served over HTTP and its local session history is separate from API history.

## Requirements

- Java 17+ (JDK), Maven 3.9+ for development.
- Docker Engine or Docker Desktop with Docker Compose v2 for the API.
- Python 3 for the HTTP integration test script.

## Run the desktop application

From the repository root:

```sh
cd Final
mvn clean verify
java -jar target/NotesLogsFinanceWorkspace.jar
```

Alternatively, launch the original Swing source directly without Maven:

```sh
java src/main/java/NotesLogsApp.java
```

The calculator supports +, -, *, /, parentheses, decimals and unary minus. Completed calculations are automatically added to session history. Users can insert results into notes, copy notes and clear history with confirmation.

## Run the containerized API

From `Final/`, copy the example environment file to `.env`:

```sh
cp .env.example .env
```

PowerShell: `Copy-Item .env.example .env`. Replace the example password with a new local-only password before starting. Do not commit `.env` or use real financial information.

```sh
docker compose up -d --build --wait --wait-timeout 180
docker compose ps
curl -fsS http://127.0.0.1:8080/health
curl -fsS 'http://127.0.0.1:8080/calculate?expr=2%2B2'
curl -fsS http://127.0.0.1:8080/history
docker compose logs app
```

On Windows PowerShell use `curl.exe` if `curl` is an alias. The API is bound to the host loopback interface by Compose, and the database port is not published. The database volume is persistent across normal container recreation. Stop using `docker compose down`; adding `--volumes` permanently deletes the project's database volume.

| Endpoint | Function |
| --- | --- |
| GET / | Service name and endpoints |
| GET /health | Checks the real database; HTTP 200 healthy, 503 degraded |
| GET /calculate?expr=2%2B2 | Evaluate expression, store in PostgreSQL, return result and save status |
| GET /history | Return up to 20 most recent persisted calculations |

The API is an academic demonstration, not a production financial service. It has no authentication, TLS or per-user history. Keep it local, use synthetic data and see the security review.

## Automated tests

```sh
mvn --batch-mode clean verify
```

JUnit tests exercise both the Swing and API arithmetic engines, precedence, grouping, decimals, negative values, invalid expressions, division by zero and JSON escaping. Reports appear under `target/surefire-reports/`.

With a **disposable, isolated** Compose stack running:

```sh
python3 tests/integration_test.py --verify-persistence
```

The integration tests hit the actual Java API and PostgreSQL. They check health, routing, valid and invalid calculations, stored results, JSON handling and persistence after Compose removes and recreates containers without deleting the volume. The persistence test stops/recreates the current Compose stack; never run it against a shared or production service. With a nondefault host port, set the same `APP_PORT` environment variable before testing. Omit `--verify-persistence` for smoke checks without container recreation.

## DevOps workflow

```mermaid
flowchart LR
  A[Feature branch / PR] --> B[Every push: Maven + JUnit]
  A --> C[Every push: Docker + API / DB tests]
  B --> D[Review and merge]
  C --> D
  D --> E[Main: publish GHCR image]
  E --> F[Staging: deploy image by digest]
  F --> G[Health and smoke verification]
```

Workflow: [../.github/workflows/final-ci.yml](../.github/workflows/final-ci.yml). The registry image is separate from earlier lab images. The staging environment deploys and checks the published image by digest on a GitHub-hosted runner. The stack is intentionally removed after its verification; it is not a public, continuously running endpoint. If the instructor expects persistent staging, see [deployment options](docs/staging.md).

## Capstone requirement map

| Requirement | Evidence |
| --- | --- |
| Functional application in Git, PR workflow | `src/main/java/`, [CONTRIBUTING.md](CONTRIBUTING.md), [quality gates](docs/quality-gates.md) |
| Unit + integration CI on every push | `src/test/java/ExpressionParserTest.java`, `tests/integration_test.py`, root workflow |
| Automated staging | Root workflow, [staging instructions](docs/staging.md) |
| Docker + Compose | `Dockerfile`, `docker-compose.yml`, `.env.example` |
| GitHub Projects + sprint | [sprint documentation](docs/sprint-documentation.md), [original retrospective](docs/Retrospective.txt), [planning](docs/planning/) |
| Threat model + OWASP | [threat model](docs/threat-model.md), [OWASP review](docs/owasp-review.md) |
| Five-minute project summary | [Summary.md](docs/Summary.md) — intentionally blank for the student |

Additional original documents: [requirements](docs/requirements.md), [use cases](docs/use-cases.md), [traceability](docs/requirements-traceability-matrix.md), [ADRs](docs/ADR-records.md), [architecture update](docs/architecture.md), [SLOs](docs/slo.md), [diagrams](docs/diagrams/), [historical evidence](docs/evidence/).

## Add this release to the existing repository

The distribution ZIP is laid out like the repository root. Extract it **into your local clone** of `cptr2265-labs` so `Final/` and `.github/workflows/final-ci.yml` are at the repository root, not inside an additional folder. The included `.github/dependabot.yml` preserves the previous ZIP's entries and adds Final; if your live config has changed, merge the new entries rather than replacing them. Do not replace the entire existing `.github` directory.

Use a PR as documented in [CONTRIBUTING.md](CONTRIBUTING.md):

```sh
git switch main
git pull --ff-only
git switch -c feature/final-capstone
# Extract/copy the ZIP contents into the repo at this point.
git add Final .github/workflows/final-ci.yml .github/dependabot.yml
git diff --cached --stat
git commit -m "feat: assemble final Notes and Logs DevOps capstone"
git push -u origin feature/final-capstone
```

Open a pull request to main. Check the Final build/unit and integration jobs, obtain the required review, then merge. Verify the publish and staging jobs on main and save their evidence links. See [submission checklist](docs/submission-checklist.md) for the live GitHub and instructor-dependent steps. Do not mark work complete or claim a test passed until actual evidence exists.
