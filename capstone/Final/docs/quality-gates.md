# Final — Quality Gates

Adapted from the original Lab 15 branch protection and PR policy. The original Lab 15 screenshots are retained under `evidence/lab15/`. They are historical evidence, not proof that the new Final checks are already required. The original rules screenshot reads “Applies to 0 branches”; verify the active main branch matching rule before submission.

## Branch protection rules

For main, require pull requests and at least one approving review, up-to-date branches, and successful required checks:

- **Final Build and Unit Tests** — compile, unit tests, package the desktop application.
- **Final API and Database Integration Tests** — run against a real containerized API and PostgreSQL, including persistence on container recreation.

These names match the root Final workflow. Once the checks have appeared in GitHub, add them to the main ruleset. Older Gradebook/Checkstyle workflows can remain for prior labs, but those checks are not substitutes for Final-specific tests. No new Checkstyle gate is claimed for Final.

Require code review before merging, prevent force pushes and deletion, and maintain the existing repository policy. The publish and staging jobs run only from main after the two testing jobs succeed; they are not PR-required checks.

## Workflow

1. Make changes on a feature branch.
2. Open a pull request targeting main and link the related project issue.
3. Run automated Final checks.
4. Obtain the required approving review and address comments.
5. Ensure the branch is up to date and merge.
6. Confirm publish and staging verification succeed and record evidence.

Administrator bypass is not a substitute for review. The repository owner must verify the current settings and obtain the review if required. Automated checks can expose regressions, but do not prove full UI coverage, security or operational reliability.
