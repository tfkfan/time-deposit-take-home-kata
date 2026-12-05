# Tasks

## 1. API contract & database schema

- [ ] 1.1 Define the two operations in `openapi/api.yaml` — `GET /time-deposits` and `POST /time-deposits/update-balances` with an optional `date` query parameter — plus the `TimeDeposit` and `Withdrawal` response schemas. Verify `mvn generate-sources` emits `org.ikigaidigital.api.TimeDepositsApi` and the model classes.
- [ ] 1.2 Write `src/main/resources/db/migration/V1__init.sql` (create `time_deposits` and `withdrawals` per README, snake_case, `NUMERIC(19,2)`) and `V2__seed_deposits.sql` (four demo deposits + a couple of withdrawals). Verify Flyway applies both cleanly (`mvn flyway:migrate -Pdev` or app boot).
- [ ] 1.3 Record the endpoint-path, seed-data, and withdrawal-response-shape decisions in `ASSUMPTIONS.md`. Verify the file matches the contract in `openapi/api.yaml`.

## 2. Persistence adapters

- [ ] 2.1 Add `TimeDepositEntity`, `WithdrawalEntity`, `TimeDepositRepository` (Spring Data), and the entity↔domain mapper (`BigDecimal.valueOf`/`toDouble`). Verify a Testcontainers-backed repository test persists and reloads a deposit with its withdrawals.

## 3. Application service & REST controller

- [ ] 3.1 Implement `TimeDepositService` and its persistence port: load all deposits → map to `List<TimeDeposit>` → `TimeDepositCalculator.updateBalance` → map back → save. Verify a service unit test (mocked port) asserts literal updated balances and `lastInterestAppliedDate` without re-implementing the calculation.
- [ ] 3.2 Implement `TimeDepositsController` implementing the generated `TimeDepositsApi`, resolving `date ?: LocalDate.now()`. Verify a Testcontainers integration test of both endpoints: retrieve shape/ordering/withdrawals, update with an explicit date, update defaulting to today, and persistence after update — all literal values.
- [ ] 3.3 Add endpoint trigger instructions to `README.md` (base URL, Swagger UI path, `/v3/api-docs`, the two operations). Verify the documented URLs match the running app.

## 4. Regression-proof unit tests

- [ ] 4.1 Rewrite `TimeDepositCalculatorTest.kt` as parametrised tests asserting literal expected balances for each plan rule and the no-interest cases (≤30 days, unknown plan). Verify `mvn test` passes.

## 5. Cucumber BDD

- [ ] 5.1 Add Kotlin step definitions for `time-deposits.feature` and a `CucumberRunner` wired to the `cucumber` profile. Verify `mvn -Pcucumber test` passes against a running dev cluster (`./deploy-cluster.sh up`).

## 6. Process & release

- [ ] 6.1 Append `AI_USAGE.md` entries for this change (prompt, actions, result) and commit each logical group atomically with Conventional Commit messages. Verify the `commit-msg` hook accepts the messages and the tree stays clean per commit.
- [ ] 6.2 Regenerate `CHANGELOG.md` and derive the SemVer bump (`mvn semantic-gitlog:changelog`, `mvn semantic-gitlog:derive`). Verify `CHANGELOG.md` gains the new release entry and `pom.xml` `<version>` reflects the bump.
