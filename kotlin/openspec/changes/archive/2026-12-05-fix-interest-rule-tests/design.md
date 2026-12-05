# Design

## Context

`add-configurable-interest-rules` introduced a two-engine routing design:
`TimeDepositService` partitions deposits by plan type and age, sending legacy-eligible
basic/student/premium deposits to `LegacyInterestCalculator` and everything else to
`DroolsInterestCalculator`, whose rules live in `interest-rules.drl` (supersonic 7% after
60 days, divine 10% after 90 days). See that change's proposal and `interest-calculation`
spec for the behavior.

Two things are now out of sync with that design: the Drools tests still assert the old
"reproduce basic/student/premium" behavior, and the `Supersonic` rule matches
`planType == "divine"` (a copy/paste typo), so supersonic deposits earn nothing.

## Goals / Non-Goals

**Goals:**

- Make the Drools tests assert the actual new-plan behavior with literal values.
- Remove the now-meaningless legacy-vs-Drools parity test and pin legacy values in one
  place (`LegacyInterestCalculatorTest`).
- Correct the `Supersonic` rule so the supersonic plan actually earns 7% after 60 days.
- Add Cucumber acceptance scenarios for the new plan types.

**Non-Goals:**

- No change to the routing predicate, the legacy calculator, the REST contract, or the
  interest rates themselves (7%/10% and the 60/90-day thresholds are taken as given).

## Decisions

### 1. Fix the rule, then the tests
Correct the `Supersonic` rule to `planType == "supersonic"` first, so
`DroolsInterestCalculatorTest` can assert the real supersonic behavior rather than
encoding the typo.

### 2. Drools test asserts new plans only
`DroolsInterestCalculatorTest` drops the basic/student/premium assertions (those are the
legacy engine's job) and asserts: supersonic `100000.00` opened 2024-01-01 updated as of
2024-03-15 → `100583.33`; divine `100000.00` opened 2024-01-01 updated as of 2024-04-15 →
`100833.33`; and a legacy plan type reaching Drools (e.g. a 20-day-old basic deposit) earns
nothing.

### 3. Replace parity with routing coverage
`InterestCalculatorParityTest` is deleted. Its guarantee — legacy results are exact — is
already covered by `LegacyInterestCalculatorTest`. Routing is covered in
`TimeDepositServiceTest` by asserting a supersonic/divine deposit is recalculated through
the Drools path while a legacy deposit is recalculated through the legacy path.

### 4. Cucumber scenarios for the new plans
`time-deposits.feature` gains a supersonic scenario (100000.00 → 100583.33) and a divine
scenario (100000.00 → 100833.33), matching the literal values in the unit tests.

## Risks / Trade-offs

- [Literal values depend on `Double` arithmetic and `BigDecimal(double)` + `HALF_UP`] →
  values are pinned as literals in both unit tests and Cucumber scenarios, computed once by
  hand from the rule formula.
- [Cucumber external profile needs a reseeded database] → the new scenarios use a plain
  deposit and the existing `@Before` reset; no seed-data change is required.

## Migration Plan

- No schema or configuration change; the typo fix and test rewrites ship in one normal build.
- Rollback: revert the commit; tests return to the previous (broken) state, so rollback is
  only meaningful if the whole two-engine change is reverted.

## Open Questions

None.
