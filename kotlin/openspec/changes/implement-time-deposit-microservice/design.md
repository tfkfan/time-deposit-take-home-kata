# Design

## Context

The repo is a Spring Boot 4.2.0 / Kotlin 2.2.0 / Java 17 Maven project whose build is
already wired for the target stack: `spring-boot-starter-webmvc`, `-data-jpa`,
`-validation`, `actuator`, `springdoc-openapi` (Swagger UI + `/v3/api-docs`), Flyway
(postgres + maven plugin), OpenAPI Generator (`kotlin-spring`, `interfaceOnly`, tags
mode), Testcontainers (PostgreSQL), and Cucumber (JUnit Platform engine + a `cucumber`
surefire profile). The domain already exists as `TimeDeposit` and
`TimeDepositCalculator` at the `org.ikigaidigital` root; both must stay unchanged.
`openapi/api.yaml` is a skeleton with empty `paths` and `components`, and the Flyway
`V1__init.sql` is empty. See proposal.md for motivation.

## Goals / Non-Goals

**Goals:**

- Expose exactly the two endpoints described in the specs, generated from an OpenAPI
  contract that is the source of truth for the controller interface.
- Surround the existing calculator with a Hexagonal layer (REST adapter → application
  service → persistence adapters) without moving or editing the calculator or `TimeDeposit`.
- Persist deposits/withdrawals and seed them via Flyway (seeding is not an endpoint).
- Prove unchanged results with literal-value unit tests, Testcontainers integration tests,
  and Cucumber scenarios.

**Non-Goals:**

- No third endpoint, no input-validation/error-handling logic (explicitly out of scope).
- No change to `TimeDepositCalculator.updateBalance` or `TimeDeposit.kt`.
- Single currency; no multi-tenant or auth concerns.

## Decisions

### 1. Endpoint paths and verbs
- `GET /time-deposits` — retrieve all deposits.
- `POST /time-deposits/update-balances?date=<ISO date>` — update all balances; `date` is
  optional and defaults to today.

The brief does not pin paths; these are clean, resource-based choices. Alternative
considered: `PUT /time-deposits` for the update — rejected because the update is an
explicit side-effecting command over the whole collection and carries an optional date.

### 2. OpenAPI-first contract drives the controller
`openapi/api.yaml` declares the two operations and the `TimeDeposit` / `Withdrawal`
response schemas. The generator emits `org.ikigaidigital.api.TimeDepositsApi` (from the
`time-deposits` tag) and `org.ikigaidigital.api.model.*`. A thin
`@RestController` implements that interface. The optional `date` query parameter is
`required: false`, so the generated method receives a nullable `LocalDate`; the controller
resolves `date ?: LocalDate.now()`. Alternative: a hand-written controller — rejected
because AGENTS.md mandates OpenAPI-first with generated interfaces as the source of truth.

### 3. Package layout (Hexagonal, no move of existing classes)
- `org.ikigaidigital` — existing `TimeDeposit`, `TimeDepositCalculator` (domain; untouched).
- `org.ikigaidigital.api` — `TimeDepositsController` implementing the generated interface.
- `org.ikigaidigital.application` — `TimeDepositService` (use case) and the
  `TimeDepositPort` it depends on (inbound port on the persistence side).
- `org.ikigaidigital.persistence` — `TimeDepositEntity`, `WithdrawalEntity`,
  `TimeDepositRepository` (Spring Data), and a mapper converting entity ↔ domain and DTO.

Alternative: keep everything in one package — rejected to honour the SOLID/Hexagonal rule.

### 4. Persistence model and money handling
Entities map to `time_deposits` and `withdrawals` (snake_case via Spring Boot's default
physical naming), with a `@OneToMany` from deposit to withdrawals. Money columns are
`NUMERIC(19,2)` → `BigDecimal` in entities; the domain `balance` is `Double` (the
calculator's type), so the mapper converts with `BigDecimal.valueOf(double)` /
`toDouble()`. `BigDecimal.valueOf` uses the canonical string form and avoids
floating-point noise from `new BigDecimal(double)`. Alternative: `Double` columns —
rejected because `NUMERIC(19,2)` round-trips the 2-decimal balances exactly
(ASSUMPTIONS #2).

### 5. Flyway migrations own the schema
- `V1__init.sql`: create `time_deposits` and `withdrawals` (columns per README, snake_case).
- `V2__seed_deposits.sql`: insert the demo deposits (one per plan + one unknown plan) with
  a couple of withdrawals.

`ddl-auto: validate` means Hibernate only checks the entity mapping against the migration.
Alternative: `ddl-auto: create` — rejected; migrations are the versioned source of truth.

### 6. Update flow
`TimeDepositService.updateBalances(asOfDate)` (transactional): load all entities → map to
`List<TimeDeposit>` → `TimeDepositCalculator.updateBalance(list, date)` → map mutated
balance + `lastInterestAppliedDate` back to entities → save all → map to response DTOs.
The service never re-implements interest logic.

### 7. Testing strategy
- **Unit** (`TimeDepositCalculatorTest.kt`, rewrite): parametrised tests asserting literal
  balances for basic/student/premium/unknown/≤30-days — no calculation re-implementation.
- **Integration** (extend `AbstractPostgresIntegrationTest`): Testcontainers Postgres +
  Flyway; call both endpoints over HTTP and assert literal values, withdrawal attachment,
  ordering, optional-date default, and persistence after update.
- **Cucumber**: add Kotlin step definitions for `time-deposits.feature` and a
  `CucumberRunner` (class name avoids surefire's default `*Test` patterns). The `cucumber`
  Maven profile runs only `CucumberRunner`, targeting the dev cluster over HTTP + JDBC
  (per ASSUMPTIONS #7); default `mvn test` stays fast and container-free for the
  Cucumber suite.

## Risks / Trade-offs

- [Double ↔ BigDecimal round-trip drift] → `BigDecimal.valueOf(double)` + `NUMERIC(19,2)`;
  literal-value tests assert exact cents.
- [`ddl-auto: validate` vs entity/migration mismatch] → write the migration first and keep
  the entity mapping aligned to it exactly; any drift fails fast at startup.
- [Kotlin + Spring Boot 4 + `kotlin-spring` codegen friction (nullable query params,
  `useResponseEntity=false`)] → the pom is already configured; verify generated sources
  compile and adjust only generator config options, never the generated files themselves.
- [Cucumber suite depends on a running dev cluster] → keep it out of default `mvn test`
  (only the `cucumber` profile runs `CucumberRunner`); document the `deploy-cluster.sh`
  prerequisite.
- [Accidentally exceeding "exactly two endpoints"] → only `TimeDepositsController` carries
  business routes; actuator/springdoc endpoints are the explicitly permitted exceptions.

## Migration Plan

- Flyway applies `V1__init.sql` then `V2__seed_deposits.sql` automatically at startup;
  no manual data migration is needed (greenfield tables).
- Deploy: build image (`./build-image.sh`), start cluster (`./deploy-cluster.sh up`),
  verify `/actuator/health` and Swagger UI (`/swagger-ui.html`).
- Rollback: revert the commit; schema changes are forward-only (drop/recreate the dev
  database if needed — `docker compose down -v`).

## Open Questions

None — endpoint paths, response shape, and the dev-cluster Cucumber split are resolved
above and recorded in ASSUMPTIONS.md.
