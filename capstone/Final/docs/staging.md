# Staging deployment

The default `Final CI and Staging` workflow runs on every push and PR. After both test jobs succeed on main it builds and publishes a GHCR image, then uses the immutable published digest for a separate staging deployment.

## Configure GitHub

1. In the repository, open Settings → Environments and create `staging` if it does not exist.
2. Restrict deployment branches to main as appropriate. Do not require a review unless you want the staging run to wait for that approval.
3. In Actions permissions, allow the workflow to run. The publish job explicitly requests package write permission; the staging job requests package read permission. Check GHCR package/repository access if authentication or publication fails.
4. Open and merge the Final PR after unit and integration checks pass. On the main run, check publish and staging results.

The default needs no external paid hosting or long-lived credential. It generates a random disposable PostgreSQL password, pulls the image by digest, starts API and database with Compose, waits for health checks, exercises API operations, uploads logs/results and deletes the isolated environment. The staging job is associated with the GitHub environment named `staging`.

**Important:** This is a temporary staging deployment on a hosted runner. It is not a persistent or publicly reachable application. Confirm that this meets the instructor's staging requirement. A successful GitHub package upload alone is not proof of deployment; retain the staging job and health artifact too.

## If persistent staging is required

Use a dedicated Linux Docker host under your control (for example a VM) with Compose and a protected GitHub Actions self-hosted runner specifically for deployment, or an approved hosting provider. Keep PR testing on GitHub-hosted runners; do not run untrusted PR jobs on your staging host. Register the deployment runner only where trusted main-branch jobs can use it. Store actual database secrets in a restricted staging environment or host secrets store, and use a persistent volume.

Adapt the staging job to that host, retain digest-based pulling and health verification, remove only its disposable teardown step, and configure an appropriate authenticated HTTPS reverse proxy if access beyond localhost is required. Do not expose the current unauthenticated API directly to the internet. A host, its credentials and any public URL were not supplied, so this optional persistent deployment has not been configured or performed.

Reference: [GitHub deployment environments](https://docs.github.com/en/actions/how-tos/deploy/configure-and-manage-deployments/manage-environments).
