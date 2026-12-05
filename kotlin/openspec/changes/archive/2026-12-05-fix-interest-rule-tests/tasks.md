# Tasks

## 1. Fix the rule typo

- [x] 1.1 Change the `Supersonic plan monthly interest` rule in `interest-rules.drl` to match `planType == "supersonic"` and verify `mvn -q test-compile` succeeds.

## 2. Drools unit tests

- [x] 2.1 Rewrite `DroolsInterestCalculatorTest` to assert supersonic `100000.00` → `100583.33` (as of 2024-03-15) and divine `100000.00` → `100833.33` (as of 2024-04-15), plus a legacy plan type earning nothing through Drools; verify `mvn -q -Dtest=DroolsInterestCalculatorTest test` passes.

## 3. Routing and parity coverage

- [x] 3.1 Delete `InterestCalculatorParityTest` (legacy == Drools is no longer meaningful) and verify the legacy literal values remain covered by `LegacyInterestCalculatorTest`.
- [x] 3.2 Extend `TimeDepositServiceTest` with supersonic/divine deposits routed through the Drools engine end-to-end and verify `mvn -q -Dtest=TimeDepositServiceTest test` passes.

## 4. Acceptance scenarios

- [x] 4.1 Add supersonic and divine scenarios to `src/test/resources/features/time-deposits.feature` with literal expected balances and verify `mvn -Pcucumber test` passes.

## 5. Regression and docs

- [x] 5.1 Run the full `mvn test` from `kotlin/` and verify every test (unit, integration, Cucumber) passes with the new literal values.
- [x] 5.2 Update `ASSUMPTIONS.md` if any note about the Drools parity or plan types is now stale, and append the `AI_USAGE.md` entry for this change.

## Workflow follow-up

- Archive the change after the project's review requirements are satisfied.
