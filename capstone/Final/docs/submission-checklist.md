# Submission checklist — Dec 18

The package is prepared from the uploaded repository snapshot. Actual GitHub account actions and real environment runs cannot be inferred from local files.

## Ready in the package

- [x] Lab 15 original Swing UI and API retained, with small API validation and JSON improvements.
- [x] Java 17 Maven project, JUnit test source and API integration suite.
- [x] Dockerfile, Compose, PostgreSQL and structured logging.
- [x] Root GitHub Actions workflow for every push/PR, publish and temporary staging.
- [x] PR workflow policy, requirements, UML, ADRs, earlier sprint and deployment evidence.
- [x] Project-specific threat model, OWASP review and risk register.
- [x] Empty `docs/Summary.md` as requested.

## Complete on GitHub before submission

**Security priority:** A Lab 12 GitHub Container Registry push screenshot contains what appears to be a personal access token. Revoke it in GitHub immediately, even if you think it is expired, and remove/redact the original screenshot. It has been omitted from Final. Do not reuse or publish that token. Also verify the main ruleset matches main; the Lab 15 rules screenshot shows zero matching branches.

- [ ] Place the ZIP contents at the repository root (keep all older labs).
- [ ] Create the Final branch, commit and push; open a PR.
- [ ] Verify **Final Build and Unit Tests** and **Final API and Database Integration Tests** run and pass.
- [ ] Require those two checks and PR review in the main ruleset; obtain review and merge. Existing lab checks may still apply.
- [ ] Verify main publishes the capstone-specific GHCR package and the `staging` environment runs successfully.
- [ ] Confirm temporary staging is acceptable to the instructor, or configure persistent staging on an approved host.
- [ ] Save Actions run links, JUnit results, integration output and staging health/digest evidence.
- [ ] Add the real GitHub Projects board URL, link tasks and PRs, and update completed sprint documentation based on actual outcomes.
- [ ] Launch the desktop on a graphical machine and verify notes, buttons, keyboard, result/history, and clipboard manually.
- [ ] Check GitHub security alerts and review repository history for exposed secrets; rotate any actual leaked credentials.
- [ ] Write your own five-minute written or recorded summary in `docs/Summary.md` (architecture decisions, process followed, challenges overcome, what you would do differently).
- [ ] Submit the repository/Final link and any required project or Actions links.

Do not present original Lab 12/15 screenshots or the copied retrospective as new Final pipeline results. New runtime evidence goes in GitHub Actions artifacts or links recorded with the sprint documentation.
