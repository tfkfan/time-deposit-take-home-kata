# Tasks

## 1. Build configuration

- [x] 1.1 Add `io.cucumber:cucumber-spring` (version `${cucumber.version}`) as a test-scoped dependency in `pom.xml`. Verify `mvn -q dependency:tree -Dincludes=io.cucumber:cucumber-spring` lists it and `mvn test-compile` still succeeds.
- [x] 1.2 Repurpose the `cucumber` profile so its surefire config includes only `**/CucumberInnerRunner.*`. Verify `mvn -Pcucumber help:active-profiles` shows the profile activates.
- [x] 1.3 Add a `cucumber-external` profile whose surefire config includes only `**/CucumberExternalRunner.*`. Verify `mvn -Pcucumber-external help:active-profiles` shows the profile activates.

## 2. Shared step-definition refactor

- [x] 2.1 Add `org.ikigaidigital.bdd.TestEnvironment` (interface with `baseUrl: String` and `openConnection(): java.sql.Connection`). Verify `mvn test-compile` succeeds with the new file present.
- [x] 2.2 Refactor `TimeDepositStepDefinitions` into an `open` base class that takes a `TestEnvironment` in its constructor and uses `environment.baseUrl` / `environment.openConnection()` instead of the hard-coded `http://localhost:8080` and `jdbc:postgresql://localhost:5432/appdb` constants. Verify no host/port/credential literal remains in the file and the project still test-compiles once groups 3–4 subclasses exist.

## 3. Inner Testcontainers profile

- [x] 3.1 Add `InnerCucumberContextConfiguration` (`@CucumberContextConfiguration` + `@SpringBootTest(webEnvironment = RANDOM_PORT)` + `@Testcontainers` with a `@Container @ServiceConnection` `PostgreSQLContainer`) that exposes a `SpringTestEnvironment` bean (port from `@LocalServerPort`, connection from the injected `DataSource`). Verify the context mirrors `AbstractPostgresIntegrationTest` and compiles.
- [x] 3.2 Add `InnerTimeDepositStepDefinitions` (a `@Component` subclass of the base, glue `org.ikigaidigital.bdd.inner`) and `CucumberInnerRunner` (`@SelectClasspathResource("features")`, `cucumber.glue` = `org.ikigaidigital.bdd.inner`). Verify `mvn -Pcucumber test` passes all scenarios with no external cluster running.

## 4. External datasource profile

- [x] 4.1 Add `ExternalTestEnvironment` that reads `TEST_BASE_URL`, `TEST_DB_URL`, `TEST_DB_USER`, `TEST_DB_PASSWORD` and fails with a message listing any missing variable. Verify a unit test of the environment (or a manual run) confirms the fail-fast message names the unset variables.
- [x] 4.2 Add `ExternalTimeDepositStepDefinitions` (a no-arg subclass, glue `org.ikigaidigital.bdd.external`) and `CucumberExternalRunner` (`cucumber.glue` = `org.ikigaidigital.bdd.external`). Verify `TEST_BASE_URL=... TEST_DB_URL=... TEST_DB_USER=... TEST_DB_PASSWORD=... mvn -Pcucumber-external test` passes against a running dev cluster, and that omitting a variable fails with the clear message.

## 5. run-tests.sh entry point

- [x] 5.1 Add an executable `run-tests.sh` (no comments, `set -euo pipefail`, same `SCRIPT_DIR` convention as the other `run*.sh`) that by default runs `mvn test` then `mvn -Pcucumber test`, and with `--external` validates the four `TEST_*` variables (clear error otherwise) then runs `mvn -Pcucumber-external test`; include a `--help` usage message. Verify `./run-tests.sh --help` prints usage, `./run-tests.sh` completes the self-contained suite, and `./run-tests.sh --external` with no `TEST_*` set fails with the validation error.

## 6. Documentation & process

- [x] 6.1 Update `ASSUMPTIONS.md`: remove the now-solved "Cucumber scenarios depend on a running dev cluster" assumption and record the external-mode prerequisites (the four `TEST_*` variables, target already reachable). Verify the file no longer claims Cucumber requires a pre-started dev cluster.
- [ ] 6.2 Append `AI_USAGE.md` entries for this change (prompt, actions, result) and commit each logical group atomically with Conventional Commit messages. Verify the `commit-msg` hook accepts the messages and the working tree is clean per commit.

## Workflow follow-up

- Archive the change (`openspec archive`) after the apply phase is complete and reviewed.
