# Assumptions

Recorded as required by the kata brief (`ASSUMPTIONS.md`). The brief leaves several
details open on purpose; each is captured below with what was assumed and why.

## 1. Database table and column naming
- **Unclear:** the brief shows `timeDeposits` / `withdrawals` with camelCase column names.
- **Assumed:** PostgreSQL snake_case names — `time_deposits`, `withdrawals`, and columns
  `plan_type`, `opened_date`, `last_interest_applied_date`, `time_deposit_id`.
- **Why:** snake_case is the Postgres convention and matches JPA's
  `CamelCaseToUnderscoresNamingStrategy`; the brief's camelCase was read as a field-level
  description, not a literal SQL contract.

## 2. Money type
- **Unclear:** "Decimal" is not a PostgreSQL type name.
- **Assumed:** `NUMERIC(19, 2)` for both `balance` and `amount`.
- **Why:** a single currency is assumed and the calculator always produces 2-decimal
  balances, so fixed 2-decimal `NUMERIC` preserves values exactly and round-trips the
  legacy `Double` domain without drift.

## 3. Withdrawals are read-only data
- **Unclear:** whether withdrawals affect the balance.
- **Assumed:** withdrawals are returned as-is and never alter the balance; the
  `TimeDepositCalculator` (which must stay unchanged) knows nothing about them.
- **Why:** the calculator is the source of truth and has no withdrawal logic; changing
  balance semantics would violate "keep its behaviour unchanged".

## 4. Ordering of results
- **Unclear:** whether the list endpoints must return a specific order.
- **Assumed:** results are ordered by deposit `id` (and withdrawals by `id`) for
  deterministic responses.
- **Why:** stable output makes the Cucumber scenarios and Swagger examples reproducible.

## 5. Seeding
- **Unclear:** what seed data to use.
- **Assumed:** a Flyway migration (`V2__seed_deposits.sql`) inserts four demo deposits
  (one per plan plus one unknown-plan type) with a couple of withdrawals.
- **Why:** the brief says seeding is the implementer's job and must not be an endpoint;
  Flyway keeps seeding versioned and reproducible.

## 6. Invalid input and unknown plans
- **Unclear:** how to handle bad dates / unknown plan types.
- **Assumed:** not required (the brief explicitly says handling invalid input and unknown
  plan types is not required). Unknown plan types simply earn nothing, matching the
  existing calculator.

## 7. Cucumber integration tests run against the dev cluster, not Testcontainers
- **Unclear:** the default AGENTS.md guidance points at Testcontainers.
- **Assumed (explicit instruction):** the Cucumber suite targets the already-running dev
  cluster (`deploy-cluster.sh` / `docker/docker-compose.yml`) over HTTP + JDBC, with no
  containers started by the test itself.
- **Why:** the request was to test "on dev cluster (without test containers)". The
  dedicated `cucumber` Maven profile keeps `mvn test` limited to fast unit tests.
