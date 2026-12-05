# Tasks

## 1. Red: failing idempotency tests

- [x] 1.1 Add a `TimeDepositServiceTest` case that seeds a `basic` deposit of `1234567.00` opened `2024-01-01` with `lastInterestAppliedDate = 2024-02-15`, calls `updateBalances(2024-02-15)`, and asserts the balance stays `1234567.00`, the date stays `2024-02-15`, and the deposit is absent from `FakePort.saved`; verify `mvn -q -Dtest=TimeDepositServiceTest test` fails (red).
- [x] 1.2 Add a `TimeDepositsApiIntegrationTest` case that POSTs `date=2024-02-15` twice and asserts the second response still reports balance `1235595.81` with `lastInterestAppliedDate` `2024-02-15` (no compounding); verify `mvn -q -Dtest=TimeDepositsApiIntegrationTest test` fails (red).
- [x] 1.3 Add a Cucumber scenario `A repeated update for the same date does not re-apply interest` to `src/test/resources/features/time-deposits.feature` that seeds a basic deposit, updates as of `2024-02-15` twice, and asserts the balance is `1235595.81`; verify the inner Cucumber runner fails (red).

## 2. Implement the idempotency filter and document it

- [x] 2.1 In `TimeDepositService.updateBalances`, partition the mapped domain objects into already-updated (`lastInterestAppliedDate == asOfDate`) and pending, route and persist only the pending subset, and return all deposits in id order; verify `mvn -q -Dtest=TimeDepositServiceTest test` passes (green).
- [x] 2.2 Update `ASSUMPTIONS.md` to record the idempotency boundary (exact-date equality; already-updated deposits are not recalculated and not passed to `saveAllDeposits`) and append the `AI_USAGE.md` entry for this change; verify both files reflect the decision.

## 3. Regression

- [x] 3.1 Run `mvn clean test` from `kotlin/` and verify the full suite passes with the new idempotency cases and the existing literal legacy values unchanged.

## Workflow follow-up

- Sync the `time-deposits` delta spec to the main specs before archiving.
- Archive the change after the project's review requirements are satisfied.
