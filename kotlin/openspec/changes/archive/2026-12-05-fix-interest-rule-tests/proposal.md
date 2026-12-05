# Proposal

## Why

`add-configurable-interest-rules` landed a two-engine routing design (legacy engine for
basic/student/premium, Drools engine for new plan types), but the unit tests were not
realigned with it: `DroolsInterestCalculatorTest` still asserts the legacy plan rates on
the Drools engine and `InterestCalculatorParityTest` asserts legacy == Drools for plans the
two engines no longer share. A typo in `interest-rules.drl` (the `Supersonic` rule matches
`planType == "divine"` instead of `"supersonic"`) means the supersonic plan earns nothing.
This change fixes those tests and the one-line rule typo, and adds the missing coverage for
the new plan types.

## What Changes

- Fix `interest-rules.drl`: the `Supersonic plan monthly interest` rule matches
  `planType == "supersonic"` (7% after 60 days) instead of `"divine"`.
- Rewrite `DroolsInterestCalculatorTest` to assert literal values for supersonic
  (`100000.00` → `100583.33` after 60 days) and divine (`100000.00` → `100833.33` after 90
  days), and that legacy plan types reaching the Drools engine earn nothing.
- Replace `InterestCalculatorParityTest` (legacy == Drools is no longer meaningful) with
  routing coverage in `TimeDepositServiceTest`; legacy literal values stay pinned in
  `LegacyInterestCalculatorTest`.
- Extend `TimeDepositServiceTest` with supersonic/divine deposits routed through the Drools
  engine end-to-end.
- Add Cucumber scenarios for the supersonic and divine plan types.

## Capabilities

### New Capabilities

<!-- None: the new plan-type behavior is specified by the add-configurable-interest-rules
     change's `interest-calculation` capability. -->

### Modified Capabilities

- `test-automation`: the acceptance scenarios cover every user-facing interest behavior,
  including the new supersonic and divine plan types, with literal expected balances.

## Impact

- `src/main/resources/rules/interest-rules.drl` — correct the `Supersonic` rule's plan type.
- `src/test/kotlin/org/ikigaidigital/service/` — rewrite `DroolsInterestCalculatorTest`,
  replace `InterestCalculatorParityTest`, update `TimeDepositServiceTest`.
- `src/test/resources/features/time-deposits.feature` — add supersonic/divine scenarios.
