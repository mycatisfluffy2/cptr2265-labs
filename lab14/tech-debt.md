# Technical Debt Register

**Project:** Parking Permit Management System  
**Lab:** 14  
**Purpose:** Identify known technical debt, classify its origin, estimate remediation effort, and prioritize work based on business impact.

## Technical Debt Items

| ID    | Technical Debt Item                                                                                                                           | Type        | Business Impact                                                                | Remediation Effort (Story Points) | Priority   |
| ----- | --------------------------------------------------------------------------------------------------------------------------------------------- | ----------- | ------------------------------------------------------------------------------ | --------------------------------: | ---------- |
| TD-01 | `ParkingManager` still coordinates several parts of the application, creating a risk that future changes will make it overly complex again.   | Inadvertent | High — makes maintenance and future feature development more difficult.        |                                 5 | 1 - High   |
| TD-02 | Input validation for permit types and violation codes is limited. Unknown values may be skipped or reported without a clear recovery process. | Inadvertent | High — invalid data can lead to incomplete or confusing billing results.       |                                 5 | 2 - High   |
| TD-03 | CSV file handling is tightly coupled to the application's data-loading process. A change in the input format could require code changes.      | Inadvertent | Medium — makes the system harder to adapt to new data sources or file formats. |                                 5 | 3 - Medium |
| TD-04 | Automated test coverage for billing calculations, fines, taxes, and date calculations is limited.                                             | Inadvertent | High — calculation defects could result in incorrect customer charges.         |                                 8 | 4 - High   |
| TD-05 | Some reporting and billing logic depends on fixed assumptions about input data and permit types.                                              | Deliberate  | Medium — changes to business rules may require manual code updates.            |                                 3 | 5 - Medium |
| TD-06 | Error handling and logging could provide more useful details when input files contain malformed records.                                      | Inadvertent | Medium — makes troubleshooting data problems more difficult.                   |                                 3 | 6 - Medium |

## Prioritization Rationale

The highest priorities are improving input validation and automated test coverage because incorrect permit data or billing calculations could directly affect customers and revenue. Keeping `ParkingManager` focused on coordination is also important for long-term maintainability.

CSV handling, reporting assumptions, and error logging are medium-priority improvements. They should be addressed as the system evolves or as additional input formats and business rules are introduced.

## Estimation Notes

Story points represent relative effort, complexity, and risk rather than hours. Estimates use a simple Fibonacci-style scale (3, 5, and 8 points). Priorities reflect expected business impact and should be reviewed as project requirements change.