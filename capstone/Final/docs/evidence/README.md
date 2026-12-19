# Historical evidence

The included screenshots were copied from the original repository unchanged:

- `lab12/` — original Docker build, run and Compose work.
- `lab15/` — original startup, structured logging and repository rules.

The Lab 12 `ghcr push.png` screenshot is intentionally **not included** because it visibly contains what appears to be a GitHub personal access token. Revoke that token in GitHub settings immediately, and remove or redact the original screenshot; removing the image alone does not revoke a credential or erase repository history. The new workflow uses GitHub's built-in scoped token rather than a manually entered PAT. Do not share the old screenshot.

The Lab 15 rules screenshot shows "Applies to 0 branches" at the time it was taken. Verify that the main branch actually matches an active rule.

All included screenshots predate the Final workflow. Use actual GitHub Actions artifacts and run links for evidence of the Final build, tests and staging deployment.
