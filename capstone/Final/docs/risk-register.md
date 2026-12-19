# Final — Risk Register

Adapted from the Lab 13 risk management exercise for this project. Ratings are qualitative estimates; the live board and actual CI evidence should be updated after testing.

| Risk | Likelihood / impact | Response | Current status |
| --- | --- | --- | --- |
| The original gradebook pipeline does not test Notes & Logs | High / High | Separate Final-specific build, unit and integration workflow | Configured; live run pending |
| Staging is temporary, but a persistent host may be required | Medium / High | Confirm instructor acceptance; arrange a trusted deployment host if required | Instructor confirmation pending |
| The application is exposed without authentication | Medium / High | Loopback-only binding and synthetic data; require identity and authorization before remote access | Local control implemented; broader mitigation pending |
| Database unavailable or data lost | Medium / High | Container health checks, named volume, failed-save reporting, recreation test | Implemented; live integration run pending |
| Credentials accidentally committed | Medium / High | Ignore local environment files, do not copy original .env, use masked CI-generated credentials | Final controls configured; revoke exposed PAT from Lab 12 screenshot and remove/redact source; check earlier history |
| Requirements differ from delivered app | Medium / Medium | Document unsupported exponent and conceptual MVC, verify desktop UI | Architecture status documented |
| Final board lacks current sprint evidence | Medium / High | Link actual issues/PRs, confirm complete statuses and sprint notes | GitHub-side action pending |
| Dependency or image vulnerabilities | Medium / High | Dependabot, dependency review, actual alert remediation | Configuration added; scan status unverified |
