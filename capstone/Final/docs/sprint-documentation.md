# Sprint documentation — Notes & Logs

## Completed midterm sprint (historical)

Goal and results from the existing `midterm/Retrospective.txt`:

| Sprint objective | Reported outcome |
| --- | --- |
| Create two-column master grid: notes on left; calculator/history on right | Completed |
| Connect calculator to history and automatically add completed calculations | Completed |
| Build calculator input, number/operator buttons and results UI | Completed |
| Develop basic mathematical calculator engine | Completed |
| Build scrollable calculation history | Completed |
| Set up the overall application container/layout | Completed |

The original retrospective reports that all six tasks were completed. [Retrospective.txt](Retrospective.txt) is preserved without changes. The original [sprint review video](../../midterm/Sprint%20review%20video.mkv) remains in the repository's midterm folder. [Lab 3 planning documents](planning/) and the [original requirements](requirements.md) provide context for earlier sprint planning.

## Subsequent development evidence

- Lab 12: Docker image and Compose screenshots; historical registry publishing was documented in Lab 12 (token-bearing screenshot deliberately excluded).
- Lab 15: structured application logs, startup evidence and repository branch rules.
- Final: consolidated Lab 15 application, automated tests, staged deployment workflow and project-specific security documentation.

The original lab screenshots in [evidence](evidence/) demonstrate earlier work; Final pipeline runs and GitHub Projects updates must be captured separately.

## Final sprint — release/existing evidence checklist

Sprint goal: integrate the existing Notes & Logs work into a reproducible DevOps release.

| Suggested GitHub Project item | Status supported by this package | Acceptance evidence |
| --- | --- | --- |
| Consolidate Lab 15 application and docs | Implemented in package | Final directory and PR |
| Add calculator unit tests | Test source provided; independent local checks performed | GitHub JUnit run |
| Add API/database integration tests | Test source provided; run pending | Integration job and persistence output |
| Run CI on every push and PR | Workflow configured; live run pending | Green Actions jobs on the PR |
| Deploy published container to staging | Workflow configured; live deployment pending | Main staging job, digest, health evidence |
| Threat model and OWASP review | Written | Final docs and actual dependency alerts where applicable |
| Complete project board and sprint review | Live board verification pending | Project URL, completed items and sprint notes |
| Write five-minute summary | Student to complete | Summary.md |

## GitHub Projects and release closeout

Use the existing Notes & Logs project if one exists; alternatively create a dedicated Notes & Logs Final Capstone project connected to the repository. Do not reuse unrelated ConvertHub issue statuses as proof. The ZIP does not contain live project board metadata.

Create or link the actual Final release issues, connect each PR, assign the sprint/iteration (due Dec 18), and move items to Done only after their acceptance evidence is available. Confirm historical midterm tasks already completed in the appropriate project, and record the Final PR/Actions links and actual sprint review outcome.

- GitHub Project URL: **to add**
- Final PR URL: **to add**
- Final sprint review date/outcome: **to add after review**
- What worked, what did not, and follow-up items: **to add from the actual Final run**

Do not invent issue numbers, dates, reviews, board statuses or successful deployments.
