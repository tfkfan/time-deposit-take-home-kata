# test-automation Specification

## Purpose

Defines how the project's test suites run: the Cucumber acceptance scenarios must be
executable both against an inner Testcontainers stack and against external,
environment-configured datasources, orchestrated through a single `run-tests.sh` entry point.

## Requirements

### Requirement: Inner Testcontainers Cucumber profile
The Cucumber acceptance scenarios SHALL run against an in-process application instance
backed by a Testcontainers PostgreSQL database, without requiring any externally running
service or hard-coded host, port, or credentials.

#### Scenario: Inner profile is self-contained
- **WHEN** the inner Cucumber profile is executed
- **THEN** every acceptance scenario runs against an in-process application and a
  containerized database, using no external cluster and no fixed connection values

#### Scenario: Inner profile shares the scenario source
- **WHEN** the inner Cucumber profile runs
- **THEN** it executes the same `.feature` scenario text as the external profile

### Requirement: External datasource Cucumber profile
The Cucumber acceptance scenarios SHALL run against an externally running application and
an external datasource, with the base URL and database connection supplied through
environment variables so the same suite can target dev, stage, or prod without code changes.

#### Scenario: Connection comes from the environment
- **WHEN** the external Cucumber profile is executed
- **THEN** the application base URL and the database connection are read from environment
  variables rather than from source-code constants

#### Scenario: Same scenarios across environments
- **WHEN** the external profile runs against a dev, stage, or prod datasource
- **THEN** the identical acceptance scenarios execute against that environment's application
  and datasource

#### Scenario: Missing connection fails clearly
- **WHEN** the external profile runs without the required connection environment variables
- **THEN** the run fails with a clear message naming the missing variables

### Requirement: run-tests.sh test entry point
A `run-tests.sh` script SHALL be the single entry point for running the project's tests. It
SHALL run the self-contained inner suite by default and SHALL expose an explicit invocation
for external integration testing against an environment-configured datasource.

#### Scenario: Default run is self-contained
- **WHEN** `run-tests.sh` is invoked without arguments
- **THEN** it runs the inner Testcontainers integration suite and the inner Cucumber profile
  with no external cluster

#### Scenario: External integration testing call
- **WHEN** `run-tests.sh` is invoked with the external integration-testing flag
- **THEN** it runs the external Cucumber profile against the datasource configured by the
  environment

### Requirement: Interest rules are covered by acceptance scenarios
The Cucumber acceptance scenarios SHALL cover every user-facing interest behavior — each
plan type's interest rule, including the new supersonic and divine plans — with literal
expected balances.

#### Scenario: New plan types have acceptance scenarios
- **WHEN** the acceptance suite runs
- **THEN** the supersonic and divine plan scenarios are executed alongside the basic,
  student, and premium scenarios

#### Scenario: Scenarios assert literal expected values
- **WHEN** an interest scenario runs
- **THEN** it asserts the documented literal balance for its plan type and age without
  re-implementing the calculation
