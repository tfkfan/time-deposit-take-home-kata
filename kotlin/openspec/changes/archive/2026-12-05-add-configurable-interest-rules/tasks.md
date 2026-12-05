# Tasks

## 1. Dependencies

- [x] 1.1 Add `org.drools:drools-engine:10.2.0` and `org.drools:drools-mvel:10.2.0` to `pom.xml` and verify `mvn -q test-compile` resolves them and exposes the Drools/KIE API on the compile classpath.

## 2. InterestCalculator extension point and legacy engine

- [x] 2.1 Add the `InterestCalculator` interface with a single `updateBalance(xs: List<TimeDeposit>, asOfDate: LocalDate)` method and verify `mvn -q test-compile` succeeds.
- [x] 2.2 Add `LegacyInterestCalculator` (`@Component`) wrapping the unchanged `TimeDepositCalculator`, and `LegacyInterestCalculatorTest` asserting the documented literal values (basic `1234567.00` → `1235595.81`, student `50000.00` → `50125.00`, premium below threshold unchanged, unknown plan unchanged) plus the correct `lastInterestAppliedDate`; verify `mvn -q -Dtest=LegacyInterestCalculatorTest test` passes.

## 3. Drools rule engine

- [x] 3.1 Add `InterestRequest` (a mutable rule fact: `planType`, `balance`, `ageInDays`, `interest`) and the classpath resource `src/main/resources/rules/interest-rules.drl` with the `[Hardcoded]` awareness rules for basic/student/premium and the new `supersonic` (7% after 60 days) and `divine` (10% after 90 days) rules; verify the resource resolves on the classpath.
- [x] 3.2 Add `DroolsInterestCalculator` that builds a `KieContainer` once, creates a per-call `KieSession`, fires the rules, and applies rounding/date per the design; verify the calculator compiles and the rules build without errors.

## 4. Service routing

- [x] 4.1 Change `TimeDepositService` to constructor-inject both engines and partition deposits by plan type and age (legacy-eligible basic/student/premium → legacy engine; everything else → Drools engine); update `TimeDepositServiceTest` for dual injection while keeping the exact literal balances and dates for legacy plans; verify `mvn -q -Dtest=TimeDepositServiceTest test` passes.

## 5. Regression

- [x] 5.1 Run the full `mvn test` from `kotlin/` and verify the legacy literal expected values are unchanged.

## 6. Process and docs

- [x] 6.1 Update `ASSUMPTIONS.md` (two-engine routing, Drools owns new plan types, rules loaded from the classpath, rounding via `BigDecimal(double)` + `HALF_UP`) and remove any stale note.
- [x] 6.2 Append this change's `AI_USAGE.md` entry (prompt, actions, result) in chronological order at the bottom.

## Workflow follow-up

- Archive the change after the project's review requirements are satisfied.
- Sync the `interest-calculation` delta spec to the main specs before archiving.
- Test realignment for the new plan types (Drools unit tests, Cucumber scenarios, and the `Supersonic` rule's `planType` typo) is tracked by the separate `fix-interest-rule-tests` change.
