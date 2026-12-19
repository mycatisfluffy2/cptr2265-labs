# Final architecture decisions and requirements status

The original Lab 6 ADRs and requirement mapping are preserved verbatim as historical design documents. The original MVC choice described intended separation for the desktop app, not a claim that the entire codebase strictly implements MVC.

## Implemented architecture (Lab 15 / Final)

- **Desktop:** `NotesLogsApp.java` implements the Swing UI, event handling, arithmetic parsing and in-memory notes/history. These are logical responsibilities but not yet independently packaged MVC components.
- **API:** `AppServer.java` implements HTTP routing, arithmetic parsing, JSON responses, database persistence and structured request logging.
- **Database:** PostgreSQL runs as a separate Compose service and stores API calculations in a named volume. The API uses prepared statements. This persistence was added after the original Lab 6 decision to avoid a central repository for desktop sessions.
- **Build/deployment:** Maven compiles and tests the application. The multi-stage Docker build packages the API and runtime dependencies. GitHub Actions runs unit/integration jobs and deploys a commit-specific GHCR image to an isolated staging stack.

```mermaid
flowchart TD
  U[Desktop user] --> S[Swing interface and session history]
  S --> P[Desktop BigDecimal parser]
  C[Local API client] --> H[Java HTTP server]
  H --> A[API BigDecimal parser]
  H --> D[(PostgreSQL calculations)]
  H --> L[Structured logs]
```

The two parsers use the same arithmetic approach but are separate implementations. The unit test suite tests both to catch divergence. Desktop notes and history are not synchronized with the database; only API calculation history persists. The staging image runs the API, not a graphical desktop.

## Requirements traceability — final status

This supplements the original requirements and matrix without changing the semester artifacts.

| Original ID(s) | Implementation / verification |
| --- | --- |
| 1, 2, 4 | Four arithmetic operators, precedence and parentheses: covered by parser tests |
| 3 | Caret exponentiation remains **unimplemented** in both original Lab 15 parsers; explicitly tested as unsupported rather than falsely claiming coverage |
| 5, 6 | Swing keyboard field and calculator controls present in source; manual graphical check still required |
| 7–9 | Result output and invalid-input handling in Swing and API; parser tests and API integration cases provided |
| 10, 11 | Desktop session history and API persistent history; API tested through PostgreSQL integration suite; manual Swing check still required |
| 12, 13 | Swing notes, calculator and history layout retained; see original UML and prototype; manual UI verification still required |

Performance and availability requirements remain targets until measured. See `slo.md`. A future refactor could extract a single reusable calculator service, cleanly separate MVC responsibilities and add exponent support if still in scope.
