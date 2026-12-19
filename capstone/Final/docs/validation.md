# Validation and limitations

## Performed during consolidation

- Parsed the Maven POM and Logback XML, Compose/Actions/Dependabot YAML, and Python test syntax.
- Compiled both application Java files using the available JDK 21 compiler with source/target level 17 and temporary SLF4J compile-time stubs. The environment lacked the full Java 17 release API symbol data.
- Ran an independent Java harness using the compiled application classes (temporary SLF4J stub, not the real logging dependency). It checked 51 assertions: arithmetic in both engines, validation failures, divide-by-zero and JSON escaping. All passed.
- Reviewed the original source files and configuration and preserved original user-authored semester evidence.
- The temporary compiler/logging stub and independent harness were for local validation only and are not part of the deliverable or used in CI.

## Not performed

- Full Maven dependency resolution, JUnit/Surefire run or graphical desktop launch.
- Docker build, actual PostgreSQL integration, staging deployment, package publication, full security scan or measured SLOs.
- Live GitHub PR review, branch-rule changes or GitHub Projects updates.

Maven and Docker were unavailable in this workspace. CI is configured to execute the real Maven/JUnit and Docker Compose tests on GitHub-hosted runners. Review the actual results before making any claims. The staged release may require GHCR package permissions and GitHub environment configuration.

## Deliberate changes from Lab 15

- Moved sources and logging configuration into the standard Maven directories; preserved the Swing layout and feature behavior.
- Made the Swing parser package-visible for unit tests; added an API expression-length guard, exact route/method checks, JSON escaping and no-store/content-type headers. The original two arithmetic implementations and unsupported exponent behavior remain.
- Updated PostgreSQL JDBC from 42.7.3 to 42.7.10; added JUnit and pinned core Maven build plugins.
- Reused the non-root, multi-stage Docker deployment structure; changed the build to use Maven and bound the API's published port to host loopback.
- Added Final-specific CI, GHCR image naming, a disposable verified staging deployment and Dependabot entries without editing the historical lab workflows.
- Preserved original project documentation where accurate; adapted quality gates, SLO, architecture clarification, security and sprint documentation where the application or pipeline changed.
- Excluded the old .env, generated JAR and a historical GHCR screenshot containing a visible personal access token from the package. Revoke the exposed token and remove or redact the source screenshot. Maven rebuilds the desktop JAR. Summary.md intentionally contains no text.
