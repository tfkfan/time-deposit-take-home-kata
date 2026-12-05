# Design

## Context

Spring Boot 4.2.0 / Kotlin 2.2.0 / Java 17 Maven project (Hexagonal Architecture). The
domain `TimeDepositCalculator.updateBalance` (in `org.ikigaidigital`) encodes the
basic/student/premium plan rules in a nested `if/else` and is the source of truth for
their results — it must not be edited. Interest arithmetic uses `Double` and rounds with
`BigDecimal(interest).setScale(2, RoundingMode.HALF_UP)`; `lastInterestAppliedDate` is set
only when `interest > 0`.

The service now runs two engines side by side. `TimeDepositService` injects both the
legacy engine and the Drools rule engine and partitions deposits: a deposit whose plan
type and age match a legacy interest condition (basic > 30 days, student 31–365 days,
premium > 45 days) goes to the legacy engine; every other deposit goes to the Drools
engine, which owns the new plan types. See proposal.md for motivation.

Drools 10.2.0 is resolvable from Maven Central (verified): `org.drools:drools-engine`
transitively brings the KIE API and compiler, and `org.drools:drools-mvel` supplies the
MVEL dialect used by default in `.drl` files.

## Goals / Non-Goals

**Goals:**

- Keep interest calculation open for extension: one `InterestCalculator` abstraction, two
  cooperating implementations, no edits to `TimeDepositCalculator`.
- Preserve the legacy basic/student/premium results exactly on the legacy engine.
- Externalize the new plan rules into Drools `.drl` files so rates/thresholds are data.
- Route each deposit to exactly one engine by plan type and age.

**Non-Goals:**

- No rule hot-reload or remote KieScanner — rules load from the classpath at startup.
- No change to the REST contract, domain model shape, persistence, or error contract.

## Decisions

### 1. One-method `InterestCalculator` interface
Both engines implement a single `updateBalance(xs: List<TimeDeposit>, asOfDate: LocalDate)`
method. A single uniform operation keeps the service decoupled from which engine handles a
given deposit.

### 2. Legacy engine owns the documented plans
`LegacyInterestCalculator` (`@Component`) delegates to `TimeDepositCalculator.updateBalance`
unchanged. It handles only the basic/student/premium deposits the service routes to it, and
is the parity reference for those plans. `TimeDepositCalculator` itself is never modified.

### 3. Drools engine owns new plan types
`DroolsInterestCalculator` (`@Component`) fires rules to compute the **raw** `interest` per
deposit, then applies rounding and date bookkeeping in Kotlin with the exact legacy formula:

```kotlin
val rounded = BigDecimal(interest).setScale(2, RoundingMode.HALF_UP)
deposit.balance += rounded.toDouble()
if (interest > 0) deposit.lastInterestAppliedDate = asOfDate
```

Rules stay declarative and rate-only; money rounding stays in one Kotlin place.

### 4. Rule-fact DTO and precomputed age
Rules act on a lightweight `InterestRequest(planType, balance, ageInDays)` with a mutable
`interest` field (default `0.0`). The calculator computes `ageInDays` once per deposit in
Kotlin using `ChronoUnit.DAYS.between(openedDate, asOfDate)` — the same expression the
legacy method uses — so the rule file has no date logic.

### 5. Rule content: legacy awareness rules + new plan rules
`src/main/resources/rules/interest-rules.drl` contains:

- Three `[Hardcoded]` rules for basic/student/premium with **empty actions**, recording the
  legacy thresholds so the rule file always documents them; these deposits are handled by
  the legacy engine, and if one ever reaches Drools it correctly earns nothing.
- New plan rules: `supersonic` (`ageInDays > 60` → `balance * 0.07 / 12`) and `divine`
  (`ageInDays > 90` → `balance * 0.10 / 12`).

Unknown plans match no rule, so `interest` stays `0.0` — matching legacy.

### 6. Drools wiring and dependency
`org.drools:drools-engine:10.2.0` and `org.drools:drools-mvel:10.2.0` in `pom.xml`. At
startup, build a `KieContainer` once from the classpath resource `rules/interest-rules.drl`;
per `updateBalance` call, create a fresh `KieSession`, insert all `InterestRequest` facts,
`fireAllRules()`, read each request's `interest`, then `dispose()` the session (stateful and
not thread-safe, so a per-call session avoids fact leakage and concurrency bugs).

### 7. Plan-type routing in the service
`TimeDepositService` injects both `@Component` engines and partitions deposits with a single
predicate mirroring the legacy conditions:

```kotlin
age > 30 && ((planType == "student" && age < 366) || (planType == "premium" && age > 45 || planType == "basic"))
```

Deposits satisfying it go to the legacy engine; the rest go to the Drools engine. This
replaces the earlier `app.interest.calculator` config-selected single engine — routing is
per-deposit by plan type, so legacy plans keep their exact results while new plans come only
from the rule file.

## Risks / Trade-offs

- [New plan rules live only in DRL and are exercised through Drools] → `DroolsInterestCalculator`
  tests assert literal values for supersonic/divine; Cucumber scenarios cover them end to end.
- [Legacy/Drools split must not change basic/student/premium results] → the partition
  predicate mirrors the legacy conditions; `LegacyInterestCalculator` and `TimeDepositService`
  tests keep pinning the documented literal values.
- [Known defect: the `Supersonic` rule currently matches `planType == "divine"` instead of
  `"supersonic"`] → the `fix-interest-rule-tests` change corrects it and adds the coverage
  that proves it.
- [Age off-by-one at the 30/45/366 boundaries] → age is computed once in Kotlin; boundary
  cases are covered by the existing scenarios.
- [Larger dependency graph from the Drools runtime] → accepted; scoped to one engine and
  exercised by `mvn test`.

## Migration Plan

- Deploy is a normal build + restart (`mvn test`, then the existing image/run scripts); no
  database or schema migration. The API and its responses are unchanged for legacy plans.
- Rollback: revert the commit — legacy behavior is identical either way.

## Open Questions

None — the interface shape, Drools coordinates, rule content, rounding split, and routing
are resolved above and encoded in the specs.
