# Part A — Code Smells

This analysis deliberately uses only the five requested smell categories.

| # | Code smell | Location | Why it is a problem | Refactoring technique |
|---|---|---|---|---|
| 1 | **Long Method** | `legacy/ParkingManager.java` — `doIt()` | The method performs pricing, discount calculation, fine calculation, tax, end-date calculation, aggregation, and report formatting. It is difficult to understand, test, and safely change. | **Extract Method:** extract focused methods such as `calculatePermitFee`, `calculateFines`, `calculateEndDate`, and `formatBillingLine`. |
| 2 | **Duplicated Code** | `legacy/Utils.java` — `fmtMoney()` and `fmtMoney2()`; `legacy/ParkingManager.java` — repeated pricing branches | Both money formatters repeat the same numeric conversion and dollar-prefix logic. Student, faculty, and carpool pricing also repeat lot selection and discount logic. These copies can drift when business rules change. | **Extract Method:** have both money methods call one `formatMoney` helper. Extract the shared pricing/discount behavior into `BillingCalculator`. |
| 3 | **Feature Envy** | `legacy/Report.java` — `vehicleDesc(Permit p)` | `vehicleDesc` reads nearly every field of `Permit` and contains no report-specific state. The permit knows more about its vehicle and owner description than the reporter does. | **Move Method:** move the vehicle-description behavior to `Permit.vehicleDescription()`. |
| 4 | **Magic Numbers** | `legacy/ParkingManager.java` — rates, thresholds, discounts, and fines; `legacy/Utils.java` — tax rate and rounding scale | Literal business rules such as `45`, `60`, `4`, `0.1`, `25`, and `250` do not explain their meaning or where they belong. Changing a rule requires searching through code. | **Replace Magic Number with Symbolic Constant:** introduce named constants for rates, discounts, thresholds, fine amounts, tax rate, and rounding scale. |
| 5 | **God Class** | `legacy/ParkingManager.java` — `ParkingManager` | `ParkingManager` owns CSV loading, permit creation, pricing, fine rules, date calculation, aggregation, and reporting. The class has several unrelated reasons to change and therefore violates the Single Responsibility Principle. | **Extract Class:** extract `PermitLoader`, `BillingCalculator`, and `BillingSummary`; make `ParkingManager` coordinate these focused collaborators. |

## In-place annotations

The `lab14/annotated/` directory is a runnable copy of the original code with comments in the form:

```java
// CODE SMELL (Long Method): explanation of the problem.
```

Only **Long Method**, **Duplicated Code**, **Feature Envy**, **Magic Numbers**, and **God Class** are annotated.

## Refactoring progression

The refactored implementation in `lab14/refactored/` uses these four techniques (among others):

1. **Extract Method** — split `doIt()` into focused billing operations.
2. **Extract Class** — separate loading, calculation, and summary responsibilities.
3. **Move Method** — move `vehicleDesc()` to `Permit`.
4. **Replace Magic Number with Symbolic Constant** — name all business-rule literals.
5. **Replace Conditional with Polymorphism** — model permit types and violation types as enums.
6. **Remove Duplicated Code** — share money conversion and pricing/discount logic.

The refactor must preserve the output in `expected_output.txt` byte-for-byte.
