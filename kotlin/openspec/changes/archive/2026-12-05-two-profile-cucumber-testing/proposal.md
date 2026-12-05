# Proposal

## Why

The Cucumber BDD suite currently targets only a single, pre-started dev cluster: the step
definitions hard-code `http://localhost:8080` and `jdbc:postgresql://localhost:5432/appdb`
with fixed credentials, so `mvn -Pcucumber test` only passes after `./deploy-cluster.sh up`
(ASSUMPTIONS #7). That makes the acceptance scenarios unusable in CI and impossible to run
against real prod/stage/dev environments without hand-editing source. We need the same
scenarios to run two ways: self-contained against an inner Testcontainers stack, and
environment-driven against external datasource connections, with a single `run-tests.sh`
entry point.

## What Changes

- Split Cucumber execution into **two profiles**:
  - `cucumber` (inner): boot the app in-process on a random port backed by a Testcontainers
    PostgreSQL container, so the scenarios run with no external cluster and no hard-coded
    host/port/credentials.
  - `cucumber-external` (external): run the same scenarios as black-box HTTP + JDBC tests
    against an already-running app and an external datasource whose connection details come
    from environment variables, making the suite dev/stage/prod-ready without code changes.
- Refactor the step definitions to obtain their base URL and database connection from a
  configurable source (Spring context for inner, environment variables for external) instead
  of hard-coded constants. The `.feature` files and their scenario text stay unchanged.
- Add a `run-tests.sh` script that runs the self-contained suite by default and exposes an
  explicit external integration-testing invocation (`run-tests.sh --external`) for
  prod/stage/dev datasources.
- Add the `cucumber-spring` test dependency and two Cucumber runner suites (inner and
  external) wired to their respective profiles.
- Update `ASSUMPTIONS.md` to remove the now-solved "Cucumber depends on a running dev
  cluster" assumption.

## Capabilities

### New Capabilities

- `test-automation`: the project's test-run behaviour — the Cucumber acceptance scenarios
  SHALL be runnable in an inner Testcontainers profile and an external, environment-driven
  datasource profile, and a `run-tests.sh` entry point SHALL orchestrate both with an
  explicit external integration-testing invocation.

### Modified Capabilities

<!-- none — the time-deposits product behaviour is unchanged; only test infrastructure moves -->

## Impact

- **Build**: `pom.xml` gains the `cucumber-spring` test dependency and a `cucumber-external`
  profile; the existing `cucumber` profile is repurposed to the inner Testcontainers mode.
- **Tests**: `TimeDepositStepDefinitions` is refactored to read base URL + JDBC from a
  configurable source; new `CucumberInnerRunner`/`CucumberExternalRunner` suites and their
  environment providers replace the single `CucumberRunner`. `.feature` files are unchanged.
- **Tooling**: new `run-tests.sh` entry point (inner default + `--external` call).
- **Docs**: `ASSUMPTIONS.md` (resolve the dev-cluster assumption). `README.md` stays
  unchanged per project rules; run instructions live in `run-tests.sh` help / `RUN.md`.
- **Non-goal**: `TimeDepositCalculator.updateBalance`, `TimeDeposit.kt`, the two REST
  endpoints, and the product spec (`time-deposits`) are untouched.
