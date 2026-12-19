# Notes & Logs — STRIDE Threat Model

## 1. Scope and system overview

This replaces the ConvertHub-specific Lab 16 threat model for the Final Notes & Logs Finance Workspace. It covers the Java Swing application, Java HTTP API, PostgreSQL, Docker Compose, Maven/GitHub Actions and packaged releases.

Protected assets include financial expressions/results, desktop notes and history, stored calculation records, database credentials, application availability, build integrity and repository/registry credentials. Potential actors include unauthorized users or processes on the host, malicious web pages attempting requests to a local service, malicious dependencies or compromised contributors. Staging uses synthetic data only.

The desktop is local and session-based. The API has no identity or authorization mechanism; acceptable use is a restricted academic demo, not a shared personal finance service.

## 2. Data-flow diagram

```mermaid
flowchart TD
    U[Desktop user] -->|Expressions and notes| S[Swing UI / parser]
    S -->|Results and session history| U
    C[Local API client] -->|HTTP GET, expression| A[AppServer]
    A -->|JSON results and history| C
    A -->|Prepared SQL / credentials| DB[(PostgreSQL)]
    DB -->|Rows and health| A
    DB --> V[(Persistent volume)]
    A --> L[(Structured container logs)]
    ENV[Local .env / CI generated credentials] --> A
    ENV --> DB
    G[GitHub PR and main] --> W[Actions runner]
    W --> R[GHCR image]
    R --> T[Isolated staging Compose stack]
```

**Observed credential exposure:** A historical Lab 12 registry screenshot visibly contains what appears to be a GitHub personal access token. That screenshot is not copied into Final. Revoke it and remove/redact the source image; deletion alone does not invalidate a leaked credential.

**Trust boundaries:** untrusted input into Swing or HTTP; host loopback into the API container; API-to-database traffic over Compose's internal network; environment credentials supplied at startup; container/database volumes and logs on the host; GitHub repo to CI runner and registry. The API is bound to loopback by Compose; the DB has no host-published port. Loopback is not an authorization boundary against other local processes.

## 3. STRIDE threat register

Severity is qualitative for a local academic staging environment. Threats are identified by code/configuration review, not confirmed exploits.

| ID | Category | Threat / affected asset | Severity | Existing controls and proposed mitigation |
| --- | --- | --- | --- | --- |
| S1 | Spoofing | Any local client can act as a legitimate API user. | High | Loopback binding only; add authenticated users/tokens and enforce session identity before any remote/shared deployment. |
| S2 | Spoofing | A counterfeit release image or compromised account could impersonate the application. | High | Main-only publishing after tests; digest deployment; protect repository/registry credentials and verify release provenance/signatures. |
| T1 | Tampering | Unauthorized clients can append misleading calculations via state-changing GET. | High | Bound and parsed expressions; prepared INSERT. Move creation to POST and authenticate/authorize; add anti-CSRF protections for browser clients. |
| T2 | Tampering | Host users or an overly privileged DB identity can alter stored records or volume. | High | Internal DB network, generated staging credentials, non-root API container; use least-privilege DB roles, backups and integrity controls. |
| R1 | Repudiation | Logs show method/path/status/latency but not authenticated actors or durable audit IDs. | Medium | Preserve structured logs; introduce request IDs, actor-aware and privacy-conscious audit events, retention/access controls. |
| I1 | Information disclosure | Unauthenticated /history returns recent shared results; GET query values may be exposed to client histories or intermediaries. | High | Local-only bind, no-store response headers, synthetic data; add authorization, HTTPS, minimize retained data and use POST for submission. |
| I2 | Information disclosure | .env, database volume, exception messages and build logs could expose secrets or sensitive data. | High | Final .gitignore/.dockerignore, no historical .env copied, masked ephemeral CI passwords; restrict file/volume/log access, redact errors and rotate compromised credentials. |
| D1 | Denial of service | Long/malformed or repeated expressions and DB connections can consume resources. | Medium | 512-character API input limit, 8-thread executor, bounded history query; add rate limiting, explicit request/DB timeouts and bounded queue/connections. Desktop parser still has no equivalent size/depth bound. |
| D2 | Denial of service | DB unavailable prevents history and makes /health degraded. | Medium | Docker health checks, Compose dependency health, retry startup, 503 health/history; implement retry/recovery and backups for persistent deployments. |
| E1 | Elevation of privilege | Compromised server could use its database role to read/write or modify schema. | High | API runs as non-root; DB password not baked into image; separate DB bootstrap/migration and minimally privileged runtime role. |
| E2 | Elevation of privilege | Malicious workflow/dependency or untrusted PR might obtain privileged runner/registry access. | High | PR jobs have read-only repo permissions; publish requests package write only on main; use protected branches, dependency review and trusted/pinned Actions, no untrusted PR builds on a deployment host. |

## 4. Security verification plan

| Control | Verification |
| --- | --- |
| Input validation | Unit tests reject malformed input and divide by zero; integration tests verify invalid/oversized expressions return 400 and do not append history. |
| JSON handling | Test tabs and escaped control characters; integration verifies JSON parses and stored expression round-trips. |
| Database connectivity and persistence | Health returns 200 when DB is reachable; integration recreates isolated Compose containers without deleting the volume and verifies a saved calculation survives. |
| Network exposure | Inspect Compose configuration and actual published ports; API on 127.0.0.1, DB not published. |
| Secrets | Check staged diff, image build context and repository history; do not print secret values. Ensure any real historical credential is rotated. |
| Release integrity | Verify Actions tests, PR review, SHA tag, published digest and staging deployment evidence. Review Dependabot/security alerts; no scan result is assumed. |

The tests are implemented. Actual Maven/JUnit, Docker integration and deployed-stage verification must be run on GitHub or a suitable local environment; see validation notes.

## 5. Priorities before any production release

1. Add authentication/authorization and isolate each user's data; require TLS and use non-GET mutation.
2. Enforce least-privilege database access, resource limits, credential rotation, and protected data/log retention.
3. Add dependency/image scanning, trusted release signing or provenance, security event alerting and backup/restore tests.

The current service is appropriate only as a restricted educational demo with synthetic data. This document is not a certification that the application is secure.
