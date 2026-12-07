# Lab 15 - Quality Gates

## Branch Protection Rules

Branch protection rules are configured on the main branch to improve the quality and reliability of the code in this repository.

### Required Approving Review

At least one approving review is required before a pull request can be merged. This helps identify bugs, improve code readability, and ensure that changes meet project requirements.

### Required CI Checks

The following continuous integration checks are required before merging:

- Build Application
- Unit Tests
- Integration Tests
- Checkstyle Static Analysis

These checks help ensure that the application compiles successfully, functions correctly, and meets coding standards. Failed required checks prevent normal pull request merges.

Docker deployment jobs are not required before merging because they run after changes are pushed to the main branch.

### Up-to-Date Branches

Branches must be up to date with the main branch before merging. This ensures that changes are tested against the latest version of the code and reduces the risk of integration problems.

## Workflow

1. Make changes on the develop branch.
2. Create a pull request to the main branch.
3. Run the automated CI checks.
4. Obtain at least one approving review.
5. Ensure the branch is up to date.
6. Merge the changes into main.

## Quality Benefits

These quality gates reduce the risk of introducing bugs, broken builds, and poorly written code into the main branch. Automated testing and code reviews work together to maintain a stable and reliable application.

Administrator bypass remains available because this is an individually maintained academic repository.