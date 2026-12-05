# Proposal

## Why

`TimeDepositCalculator.updateBalance` encodes the basic/student/premium plan interest
rules as a nested `if/else` over plan types and age thresholds inside the production
class. Adding a plan or changing a rate means editing production code and redeploying.
This change makes interest calculation extensible (Open-Closed Principle) behind an
`InterestCalculator` interface, keeps the proven legacy rules on a legacy engine, and
routes new plan types to a Drools rule engine whose rules live in external `.drl` files,
so new plans can be added without recompiling application code.

## What Changes

- Introduce an `InterestCalculator` extension point (interface) that owns the
  `updateBalance` operation.
- Keep `TimeDepositCalculator.updateBalance` untouched and wrap it in a
  `LegacyInterestCalculator` so the exact, production-proven basic/student/premium
  results are preserved.
- Add a `DroolsInterestCalculator` that evaluates externalized Drools `.drl` rules — the
  engine that owns the new plan types and any plan not handled by the legacy rules.
- Wire `TimeDepositService` to both engines and route deposits by plan type and age:
  legacy-eligible basic/student/premium deposits use the legacy engine; every other
  deposit uses the Drools engine.
- Externalize the rules in `interest-rules.drl`: legacy plan thresholds are recorded as
  `[Hardcoded]` awareness rules with empty actions, and the new plan types (supersonic 7%
  after 60 days, divine 10% after 90 days) are editable rule data.
- **Legacy behavior is unchanged** for basic/student/premium; tests keep asserting the
  same literal expected values for those plans.

## Capabilities

### New Capabilities

- `interest-calculation`: the interest calculation engine's extension contract — a
  pluggable `InterestCalculator` abstraction, a legacy engine for the documented plans, a
  Drools-based rule engine whose new-plan rules are externalized and editable without code
  changes, and the guarantee that legacy plan results stay unchanged.

### Modified Capabilities

<!-- None: the documented basic/student/premium behavior in `time-deposits` is unchanged;
     the new plan types belong to the new `interest-calculation` capability. -->

## Impact

- `pom.xml` — add `org.drools:drools-engine` and `org.drools:drools-mvel` (10.2.0).
- `service/` — `InterestCalculator` interface, `LegacyInterestCalculator`,
  `DroolsInterestCalculator`, and an `InterestRequest` rule fact; `TimeDepositService`
  injects both engines and partitions deposits by plan type and age.
- `src/main/resources/rules/` — `interest-rules.drl` with legacy awareness rules and the
  new supersonic/divine plan rules.
- Tests — `TimeDepositServiceTest` (dual-engine injection + routing), a
  `DroolsInterestCalculator` unit test, and a `LegacyInterestCalculator` unit test
  asserting literal values.
- `ASSUMPTIONS.md` / `AI_USAGE.md` — record new assumptions and the workflow entry.
