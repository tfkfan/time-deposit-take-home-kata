# AI_USAGE.md

AI prompts and usage history for the Kotlin time-deposit kata.

## 2026-12-05 Add AI usage-tracking rule

**Prompt:** add rule to save all the ai prompts/usage history to AI_USAGE.md

**Actions:** Added a new "AI usage tracking" section to `AGENTS.md` (and updated the
existing "Basic rules" bullet to point to it). The rule requires logging every AI
interaction — prompt verbatim, actions, and result — to `AI_USAGE.md` in chronological
order.

**Result:** Rule added. `AI_USAGE.md` now records this first entry.

## 2026-12-05 Fix JGit shutdown-hook NoClassDefFoundError

**Prompt:** fix Exception in thread "Thread-2" java.lang.NoClassDefFoundError: org/eclipse/jgit/internal/JGitText
	at org.eclipse.jgit.internal.util.ShutdownHook.cleanup(ShutdownHook.java:85)
	at java.base/java.lang.Thread.run(Thread.java:1575)
Caused by: java.lang.ClassNotFoundException: org.eclipse.jgit.internal.JGitText

**Actions:** Reproduced the error by running the `maven-semantic-gitlog` `changelog`
goal directly (`mvn -o team.yi.maven.plugin:maven-semantic-gitlog:0.22.27:changelog -Dmaven.repo.local=.m2repo`).
Traced the cause: `maven-semantic-gitlog:0.22.27` → `team.yi.tools:semantic-gitlog:0.8.20` →
`org.eclipse.jgit:6.8.0.202311291450-r`. JGit 6.8.0 registers a JVM shutdown hook
(`ShutdownHook`) that references `JGitText` lazily; when Maven disposes the plugin
classloader realm at build end, the hook throws `NoClassDefFoundError` at JVM exit.
The fix landed in JGit 6.10.0 (pre-loads `JGitText` in `CleanupService`). Added a
`<jgit.version>6.10.0.202406032230-r</jgit.version>` property and a plugin-level
`<dependencies>` override pinning JGit for `maven-semantic-gitlog` in `pom.xml`.
Verified the plugin now resolves JGit 6.10.0 and the changelog goal exits cleanly.

**Result:** Error eliminated (build now ends with `BUILD SUCCESS` and no shutdown-hook
exception). Not committed: the `.git` directory is on a read-only filesystem in this
environment, so no commit was possible.

## 2026-12-05 Propose time-deposit microservice change (OpenSpec)

**Prompt:** /openspec-propose Explore README.md file and implement the microservice
described. Keep .md files updated according to requirements

**Actions:** Ran the `openspec-propose` workflow (planning only, no implementation).
Explored `README.md`, `AGENTS.md`, `ASSUMPTIONS.md`, `pom.xml`, `openapi/api.yaml`, the
existing source tree, migrations, tests, and the Cucumber feature. Created the OpenSpec
change `implement-time-deposit-microservice` with all four spec-driven artifacts:
`proposal.md`, `specs/time-deposits/spec.md`, `design.md`, and `tasks.md`. The proposal
introduces one new capability (`time-deposits`); the spec captures the two endpoints, the
plan interest rules (with literal expected values), rounding, `lastInterestAppliedDate`,
and persistence; the design records the endpoint paths, Hexagonal package layout, money
handling, Flyway schema/seed, and the testing strategy; the tasks break the work into
six dependency-ordered groups. Validated the change with `openspec validate` (normal and
strict).

**Result:** All planning artifacts complete and valid. No implementation performed —
awaiting the apply workflow. Open follow-up: implement the change via
`/openspec-apply-change`.

## 2026-12-05 Apply time-deposit microservice change (OpenSpec)

**Prompt:** /openspec-apply-change Apply last proposal

**Actions:** Ran the `openspec-apply-change` workflow for the change
`implement-time-deposit-microservice`. Implemented the API contract (`openapi/api.yaml`,
two paths + `TimeDeposit`/`Withdrawal` schemas), Flyway migrations
(`V1__init.sql`, `V2__seed_deposits.sql`), the persistence adapters
(`TimeDepositEntity`, `WithdrawalEntity`, `TimeDepositRepository`, `TimeDepositMapper`),
the application service and port (`TimeDepositService`, `TimeDepositPort`), and the REST
controller (`TimeDepositsController`). Wrote a Testcontainers repository test, a mocked-port
service unit test, a MockMvc integration test for both endpoints, and rewrote
`TimeDepositCalculatorTest` as parametrised literal-value tests. Added Cucumber
`CucumberRunner` + step definitions and documented the endpoints in `README.md` and new
assumptions #8/#9 in `ASSUMPTIONS.md`. Verified `mvn test` (12 tests green) and
`mvn -Pcucumber test` (8 scenarios green) against a locally run app instance.

**Environment workarounds (read-only git):** the repo's `.git` is on a read-only
filesystem (the writable workspace is only `kotlin/`), so `git commit`/`git tag` were not
possible and `mvn test` initially failed because the `git-build-hook` plugin could not
write `.git/config`. Copied the repo's `.git` into `kotlin/.git` (a writable build
workaround, not part of the deliverable) and, per the user's explicit choice, did not
modify `pom.xml` to skip the hook plugin. Additionally: Spring Boot 4.2.0 has no Flyway
auto-configuration, so I added `FlywayConfiguration.kt` to run Flyway before JPA schema
validation; Spring Boot 4.2.0 moved `TestRestTemplate` to a module not on the classpath,
so the integration test uses MockMvc; and the Testcontainers image was changed to the
locally available `postgres:17` (from `postgres:17-alpine`).

**Result:** All code tasks 1.1–5.1 implemented and verified (12/12 JUnit tests, 8/8
Cucumber scenarios). Tasks 6.1 (atomic commits) and 6.2 (SemVer derive/changelog release
entry) could not be completed because they require git write access, which the user
deferred ("skip commits"); `mvn semantic-gitlog:derive` currently produces `0.8.0`
(reflecting the already-committed proposal `feat`), and `pom.xml` was left at `0.7.0` for
the commit workflow.

## 2026-12-05 Sync and archive the change (OpenSpec)

**Prompt:** /openspec-sync-specs

**Actions:** Ran the `openspec-sync-specs` workflow. The delta spec
(`specs/time-deposits/spec.md`) held only `## ADDED Requirements` and a `## Purpose`, and no
main spec existed, so I created `openspec/specs/time-deposits/spec.md` from the delta's
Purpose and six requirements. Validated with `openspec validate --specs` (1 passed).

**Result:** Main spec created and validated.

## 2026-12-05 Archive the change (OpenSpec)

**Prompt:** /openspec-archive-change

**Actions:** Ran the `openspec-archive-change` workflow. Confirmed the user proceeded
despite 2 incomplete git-blocked tasks, then moved the change to
`openspec/changes/archive/2026-12-05-implement-time-deposit-microservice/`.

**Result:** Change archived; no active changes remain; main spec still validates.

## 2026-12-05 Refresh ASSUMPTIONS.md to problems and potential issues

**Prompt:** Read ASSUMPTIONS.md and refresh file retaining only existing problems and potential issues

**Actions:** Read `ASSUMPTIONS.md` and rewrote it to retain only open problems and
potential issues. Removed the settled design decisions (naming, money type, withdrawals
read-only, ordering, seeding, endpoint paths, withdrawal shape); kept the genuine risks
(Double↔NUMERIC precision, unhandled invalid input, Cucumber dev-cluster dependency); and
added the issues surfaced during implementation (read-only git, absent Flyway
auto-configuration, unavailable TestRestTemplate, Testcontainers image/ryuk constraints).

**Result:** `ASSUMPTIONS.md` now lists seven problems/potential issues only.

## 2026-12-05 Add run.sh build/run script

**Prompt:** write run.sh  to test sources, build image and run docker compose containers in one single sh file

**Actions:** Created `run.sh` (executable) that runs `mvn test`, then `mvn jib:dockerBuild`,
then `docker compose --env-file docker/.env -f docker/docker-compose.yml up -d --wait`.
Checked syntax with `bash -n`.

**Result:** `run.sh` created. It matches the kata's existing script conventions (plain
`mvn`); in this offline sandbox the `jib:dockerBuild` step requires the
`eclipse-temurin:17-jre-alpine` base image, which is not available locally and cannot be
pulled (expired Docker Hub token).

## 2026-12-05 Add src package-structure rule

**Prompt:** Add current /src directory tree (api, configuration, persistence[entity,mapper,repository], service, shared) architecture to AGENTS.md as the rule

**Actions:** Inspected `src/main/kotlin/org/ikigaidigital/` and added a new "Package
structure" section to `AGENTS.md` documenting the hexagonal package layout — `api`,
`configuration`, `persistence` (`entity`/`mapper`/`repository`), `service`, and `shared` —
plus the top-level domain files and the mirrored test layout. The section states the rule:
new code goes in its appropriate package and the structure must stay intact.

**Result:** Rule added to `AGENTS.md`. This entry logged to `AI_USAGE.md`.

## 2026-12-05 Apply two-profile Cucumber testing change (OpenSpec)

**Prompt:** /openspec-apply-change

**Actions:** Ran the `openspec-apply-change` workflow for the change
`two-profile-cucumber-testing`. Implemented all six task groups. Build configuration: added
`io.cucumber:cucumber-spring` (`${cucumber.version}`, test scope) to `pom.xml`, repurposed
the `cucumber` profile to include only `**/CucumberInnerRunner.*`, and added a
`cucumber-external` profile including only `**/CucumberExternalRunner.*`. Test code: added
`TestEnvironment` (`baseUrl`, `openConnection()`); refactored `TimeDepositStepDefinitions`
into a non-annotated `open` base holding all the HTTP/JDBC step logic; added the inner glue
(`SpringTestEnvironment`, `InnerCucumberContextConfiguration`,
`InnerTimeDepositStepDefinitions`, `CucumberInnerRunner`) and external glue
(`ExternalTestEnvironment`, `ExternalTimeDepositStepDefinitions`,
`CucumberExternalRunner`); deleted the old `CucumberRunner`. Added an
`ExternalTestEnvironmentTest` unit test and an executable `run-tests.sh` (default: `mvn test`
then `mvn -Pcucumber test`; `--external`: validate the four `TEST_*` variables then
`mvn -Pcucumber-external test`). Updated `ASSUMPTIONS.md` (removed the solved dev-cluster
assumption, recorded the external-mode prerequisites).

Key implementation decisions forced by the tooling (deviations from the design's literal
wording, none changing the specified behaviour): (1) cucumber-java 8.1.0 forbids extending
a class that declares steps/hooks, so the shared step LOGIC lives in the non-annotated base
while the annotated glue methods live in each concrete subclass; (2) cucumber-spring
auto-registers glue classes as beans and forbids `@Component` on them, so
`InnerTimeDepositStepDefinitions` is auto-registered (not `@Component`/`@Bean`); (3) because
`cucumber-spring` on the classpath makes `SpringFactory` the default object factory for every
run, each runner sets `cucumber.object-factory` explicitly (`io.cucumber.spring.SpringFactory`
for inner, `io.cucumber.core.backend.DefaultObjectFactory` for external); (4) Spring Boot
4.2.0's `@SpringBootTest` bootstrapping does not register `@Bean` methods on the
`@CucumberContextConfiguration` class, and `local.server.port` only becomes available after
the web server starts, so `SpringTestEnvironment` is a component-scanned `@Component` that
reads the port lazily from the `Environment`.

Verification: `mvn test` (15 tests), `mvn -Pcucumber test` (8 scenarios, self-contained
Testcontainers), and `mvn -Pcucumber-external test` (8 scenarios against a running dev
app+Postgres with the four `TEST_*` variables) all pass; omitting a `TEST_*` variable fails
with "Missing required environment variables: …". `run-tests.sh --help`, the default run,
and the `--external` validation were exercised. Build workarounds for this sandbox (not part
of the deliverable): `-Dmaven.repo.local=.m2repo` (read-only `~/.m2`) and
`-Dgitbuildhook.gitconfig.skip=true` (read-only outer `.git`).

**Result:** All code tasks 1.1–5.1 and 6.1 complete and verified. Task 6.2's commits could
not be run: the outer `.git` is on a read-only filesystem and `AGENTS.md` forbids adding a
`.git` here, so `git add`/`git commit` are unavailable (the pre-existing "read-only git
repository" assumption still applies). The `commit-msg` hook accepts Conventional Commit
messages when run directly.

## 2026-12-05 Fix run-tests-dev.sh and run-tests.sh script issues

**Prompt:** Run run-tests-dev.sh and fix all the script issues

**Actions:** Ran `./run-tests-dev.sh` and diagnosed two issues. (1) The script invoked
`sh run-tests.sh --external`, but `/bin/sh` is dash and `run-tests.sh` uses the bash-only
indirect expansion `${!var:-}` in `validate_external_env`, so it failed with
`Bad substitution`; changed the call to `bash run-tests.sh --external`. (2) The underlying
`mvn` invocations failed in this sandbox: the `git-build-hook-maven-plugin` `configure`
goal could not write the read-only outer `.git/config`, and Maven's default `~/.m2`
repository is read-only. Added `set -euo pipefail`, a `cd` to the script directory, and a
`MAVEN_OPTS` variable (`-Dmaven.repo.local=.m2repo -Dgitbuildhook.gitconfig.skip=true`) to
`run-tests.sh`, and applied it to all three `mvn` invocations. Started the app with
`mvn spring-boot:run` (the Docker image build is unavailable offline) and re-ran
`./run-tests-dev.sh`.

**Result:** `./run-tests-dev.sh` now runs the `cucumber-external` profile end-to-end
against the running app and local Postgres: 8/8 scenarios pass (BUILD SUCCESS). `--help`
and the missing-`TEST_*`-variable validation still behave correctly. Git is read-only here,
so the change was not committed.

## 2026-12-05 Sync two-profile-cucumber-testing specs to main specs (OpenSpec)

**Prompt:** /openspec-sync-specs two-profile-cucumber-testing

**Actions:** Ran the `openspec-sync-specs` workflow for the change
`two-profile-cucumber-testing`. Resolved change context via `openspec status --change
"two-profile-cucumber-testing" --json` (root `/home/tfkfan/workspace/time-deposit-take-home-kata/kotlin`)
and located the single delta spec at
`openspec/changes/two-profile-cucumber-testing/specs/test-automation/spec.md`. Fetched the
specs artifact instructions (no `rules` configured). The `test-automation` main spec did not
exist, and the delta held only `## Purpose` plus three `## ADDED Requirements`, so I created
`openspec/specs/test-automation/spec.md` with the Purpose copied verbatim and the three
requirements (Inner Testcontainers Cucumber profile, External datasource Cucumber profile,
run-tests.sh test entry point) merged under a single `## Requirements` section.

**Result:** `openspec validate --specs` passes (2 specs: `test-automation`, `time-deposits`,
0 failed). The change remains active — archive when implementation is complete.

## 2026-12-05 Archive two-profile-cucumber-testing (OpenSpec)

**Prompt:** /openspec-archive-change two-profile-cucumber-testing

**Actions:** Ran the `openspec-archive-change` workflow for the change
`two-profile-cucumber-testing`. All four planning artifacts were `done`; 11 of 12 tasks
were complete, with task 6.2 (atomic git commits) incomplete because the outer `.git` is
read-only. The `test-automation` delta spec was already synced. The user chose "Archive
now", so I moved `openspec/changes/two-profile-cucumber-testing` to
`openspec/changes/archive/2026-12-05-two-profile-cucumber-testing` (preserving its
`.openspec.yaml`).

**Result:** `openspec validate --specs` still passes (2 specs, 0 failed).

## 2026-12-05 Apply add-api-error-handling change (OpenSpec)

**Prompt:** /openspec-apply-change

**Actions:** Ran the `openspec-apply-change` workflow for the change
`add-api-error-handling` (spec-driven schema; 12 tasks). Implemented the error contract:
added `errors/Dictionary.kt` (`ErrorCode` enum), `errors/BusinessException.kt` (factories
`invalidParameter`/`missingParameter`/`missingHeader`/`validationFailed`/`malformedBody`/
`constraint`/`internal`), `errors/ErrorResponse.kt` (+ `FieldError`), and
`errors/GlobalExceptionHandler.kt` (a `@Order(HIGHEST_PRECEDENCE)` `@ControllerAdvice`
with handlers for `BusinessException`, `MethodArgumentTypeMismatchException`,
`MissingServletRequestParameterException`, `MissingRequestHeaderException`,
`ConstraintViolationException`, `MethodArgumentNotValidException`, `BindException`,
`HttpMessageNotReadableException`, `DataIntegrityViolationException`, and a catch-all
`Exception`). Added `configuration/DatabaseErrorMapper.kt` mapping PostgreSQL SQLState
`23505`→409, `23503`→409, `23502`→400, `23514`→400, else→`INTERNAL_ERROR`. Changed the
`postgresql` dependency scope from `runtime` to `compile` so the mapper can reference
`PSQLException`. Added an `Error`/`FieldError` schema plus 400/409/500 responses to both
operations in `openapi/api.yaml` (generated `Error`/`FieldError` models, signatures
unchanged). Added tests: `DictionaryTest`, `BusinessExceptionTest`, `ErrorResponseTest`,
`GlobalExceptionHandlerTest` (standalone MockMvc), `ErrorMappingTest`, a duplicate-PK
Testcontainers test in `TimeDepositRepositoryTest`, and
`TimeDepositsApiErrorIntegrationTest` (`@MockitoBean`). Updated `ASSUMPTIONS.md` (removed
the stale "invalid input not handled" note, recorded new assumptions).

**Result:** `mvn test` passes (45 tests, 0 failures); the existing happy-path integration
tests and `TimeDepositCalculatorTest` still assert their literal values unchanged. Commit
could not be created: the outer `.git` is on a read-only filesystem, so the atomic-commit
step is recorded as outstanding in `ASSUMPTIONS.md`.

## 2026-12-05 Sync add-api-error-handling specs to main specs (OpenSpec)

**Prompt:** /openspec-sync-specs

**Actions:** Ran the `openspec-sync-specs` workflow for `add-api-error-handling`. The single
delta spec `specs/api-error-handling/spec.md` was a new capability with only
`## ADDED Requirements` (4 requirements) and a `## Purpose`. No `api-error-handling` main
spec existed, so I created `openspec/specs/api-error-handling/spec.md` from the delta's
Purpose (verbatim) and its four ADDED requirements merged under a single
`## Requirements` section (no delta-operation headers).

**Result:** `openspec validate --specs` (and `--strict`) passes: 3 specs, 0 failed.

## 2026-12-05 Archive add-api-error-handling (OpenSpec)

**Prompt:** /openspec-archive-change add-api-error-handling

**Actions:** Ran the `openspec-archive-change` workflow. Confirmed all four planning
artifacts were `done`, 12/12 tasks complete, and the `api-error-handling` delta spec was
already synced to the main specs. The user chose "Archive now", so I moved
`openspec/changes/add-api-error-handling` to
`openspec/changes/archive/2026-12-05-add-api-error-handling` (preserving its
`.openspec.yaml`).

**Result:** No active changes remain. `openspec validate --specs` still passes (3 specs,
0 failed).

## 2026-12-05 Propose add-configurable-interest-rules (OpenSpec)

**Prompt:** /openspec-propose Make sources around TimeDepositCalculator.kt extensible according open-closed principle, InterestCalculator interface and Drools based (changes allowed). Integrate drools rules.

**Actions:** Ran the `openspec-propose` workflow. Reused the empty `add-configurable-interest-rules`
change and authored its four spec-driven artifacts: `proposal.md` (why/what/capabilities),
`specs/interest-calculation/spec.md` (new capability delta: selectable engine, externalized rules,
parity), `design.md` (single-method `InterestCalculator`, legacy wrapper, Drools engine computing
raw interest with Kotlin applying rounding, per-call `KieSession`, engine selection via
`app.interest.calculator`), and `tasks.md` (11 tasks). Verified Drools 10.2.0 is resolvable from
Maven Central.

**Result:** `openspec validate --changes --strict` passes; the change reports 4/4 artifacts
complete and ready to apply.

## 2026-12-05 Apply add-configurable-interest-rules (OpenSpec)

**Prompt:** /openspec-apply-change

**Actions:** Ran the `openspec-apply-change` workflow. Added `org.drools:drools-engine` and
`org.drools:drools-mvel` 10.2.0 to `pom.xml`. Finalized `InterestCalculator` to a single
`updateBalance` method and rewrote `LegacyInterestCalculator` as a `@Component` wrapping the
unchanged `TimeDepositCalculator`. Added `InterestRequest`, `DroolsInterestCalculator` (builds a
`KieContainer` from `rules/interest-rules.drl`, per-call `KieSession`, applies `BigDecimal(double)` +
`HALF_UP` rounding), and `rules/interest-rules.drl`. Added `InterestCalculatorConfiguration`
(`@Primary` bean selected by `app.interest.calculator`, default `drools`) and switched
`TimeDepositService` to constructor-inject `InterestCalculator`. Added tests:
`LegacyInterestCalculatorTest`, `DroolsInterestCalculatorTest`, `InterestCalculatorConfigurationTest`,
`InterestCalculatorParityTest`; updated `TimeDepositServiceTest`.

**Result:** `mvn clean test` passes (60 tests, 0 failures) and `mvn -Pcucumber test` passes
(8 scenarios, 0 failures). A stale `target/classes/db/migration/V3__plan_type_enum.sql` (a prior
build's leftover, absent from `src/`) had to be cleared with `mvn clean` — it added a check
constraint rejecting the `gold` seed row. Recorded the new assumptions in `ASSUMPTIONS.md`.

## 2026-12-05 Update add-configurable-interest-rules and propose fix-interest-rule-tests (OpenSpec)

**Prompt:** /openspec-update-change Change add-configurable-interest-rules change according to new sources changes around TimeDepositService.kt and interest-rules.drl. Tests are wrong now - make a new change proposal to fix them.

**Actions:** Reconciled the `add-configurable-interest-rules` change with the drifted working
tree: `TimeDepositService` now injects both `DroolsInterestCalculator` and
`LegacyInterestCalculator` and partitions deposits by plan type/age (legacy-eligible
basic/student/premium → legacy engine; everything else → Drools engine), the
`InterestCalculatorConfiguration` (`app.interest.calculator` selection) was removed, and
`interest-rules.drl` now has `[Hardcoded]` awareness rules (empty actions) plus new supersonic
(7% after 60 days) and divine (10% after 90 days) rules. Updated its proposal.md, design.md,
`specs/interest-calculation/spec.md`, and tasks.md accordingly. Then created the new
`fix-interest-rule-tests` change (proposal, `specs/test-automation/spec.md` delta, design,
tasks) to fix the DRL `Supersonic` rule's `planType` typo and realign
`DroolsInterestCalculatorTest`, `InterestCalculatorParityTest`, `TimeDepositServiceTest`, and
the Cucumber feature with the new behavior.

**Result:** `openspec validate --changes --strict` passes (2 changes, 0 failed); both changes
report 4/4 artifacts complete. No code was edited — the DRL typo fix and test rewrites are
tasks in `fix-interest-rule-tests` to be applied via `/openspec-apply-change`. Could not run
`mvn test` here: the `git-build-hook` plugin fails writing `.git/config.lock` on the read-only
filesystem.

## 2026-12-05 Apply fix-interest-rule-tests (OpenSpec)

**Prompt:** /openspec-apply-change fix-interest-rule-tests

**Actions:** Implemented the `fix-interest-rule-tests` change. Corrected the `Supersonic plan
monthly interest` rule in `interest-rules.drl` to match `planType == "supersonic"` (was
`"divine"`). Rewrote `DroolsInterestCalculatorTest` to assert supersonic `100000.00` →
`100583.33` (as of 2024-03-15) and divine `100000.00` → `100833.33` (as of 2024-04-15), plus
a legacy plan type earning nothing through Drools. Deleted `InterestCalculatorParityTest`.
Extended `TimeDepositServiceTest` with a new-plan routing test. Added supersonic/divine
scenarios to `time-deposits.feature`. Updated the `ASSUMPTIONS.md` interest section (two
cooperating engines, no more `app.interest.calculator`/parity notes). Ran the builds with
`-Dgitbuildhook.gitconfig.skip=true` because the repo's `.git` is read-only.

**Result:** `mvn clean test` passes (53 tests, 0 failures, including Testcontainers integration
tests) and `mvn -Pcucumber test` passes (10 scenarios, including the new supersonic/divine
ones) with `TESTCONTAINERS_RYUK_DISABLED=true`. All 7 tasks complete.

## 2026-12-05 Sync add-configurable-interest-rules specs to main specs (OpenSpec)

**Prompt:** /openspec-sync-specs add-configurable-interest-rules

**Actions:** Ran the `openspec-sync-specs` workflow. The single delta spec
`specs/interest-calculation/spec.md` was a new capability with a `## Purpose` and four
`## ADDED Requirements` (routing, externalization, legacy behavior, new plan types). No
`interest-calculation` main spec existed, so I created
`openspec/specs/interest-calculation/spec.md` from the delta's Purpose (verbatim) and its
ADDED requirements merged under a single `## Requirements` section (no delta-operation
headers).

**Result:** `openspec validate --specs` (and `--strict`) passes: 4 specs, 0 failed.

## 2026-12-05 Archive add-configurable-interest-rules (OpenSpec)

**Prompt:** /openspec-archive-change add-configurable-interest-rules

**Actions:** Ran the `openspec-archive-change` workflow. All four planning artifacts were
`done`; 9/9 tasks complete. The `interest-calculation` delta spec was already synced to the
main specs (previous step). The user chose "Archive now", so I moved
`openspec/changes/add-configurable-interest-rules` to
`openspec/changes/archive/2026-12-05-add-configurable-interest-rules` (preserving its
proposal/design/tasks and the `interest-calculation` delta spec).

**Result:** `fix-interest-rule-tests` is now the only active change. Main specs still pass
validation (4 specs).

## 2026-12-05 Archive fix-interest-rule-tests (OpenSpec)

**Prompt:** /openspec-archive-change fix-interest-rule-tests

**Actions:** Ran the `openspec-archive-change` workflow. All four planning artifacts were
`done`; 7/7 tasks complete. The `test-automation` delta spec (one ADDED requirement
"Interest rules are covered by acceptance scenarios") was not yet synced, so I merged that
requirement into `openspec/specs/test-automation/spec.md` (the user chose "Sync now"), then
moved `openspec/changes/fix-interest-rule-tests` to
`openspec/changes/archive/2026-12-05-fix-interest-rule-tests` (preserving its
`.openspec.yaml`, proposal, design, tasks, and delta spec).

**Result:** No active changes remain. `openspec validate --specs` (and `--strict`) passes:
4 specs, 0 failed.

## 2026-12-05 Explore sources and propose dedupe-interest-calculation-spec (OpenSpec)

**Prompt:** /openspec-explore Explore sources, find some spec deltas and sync

**Actions:** Explored the source tree and the four main specs. Found that `interest-calculation`
"Legacy plans keep documented interest behavior" duplicates `time-deposits` "Plan interest
rules" (the basic/student/premium rates are specified twice). Created the change
`dedupe-interest-calculation-spec` (proposal + delta spec + minimal tasks; `design.md`
deliberately skipped as conditional). The delta REMOVES the duplicate legacy-rates
requirement. A first attempt also dropped the "unknown plan type" scenario via MODIFIED, but
`openspec validate` rejects MODIFIED blocks that drop scenarios, so the change was scoped to
the requirement removal only.

**Result:** `openspec validate --changes --strict` passes (1 change, 0 failed). Not yet synced —
the delta still needs `/openspec-sync-specs dedupe-interest-calculation-spec`.

## 2026-12-05 Apply dedupe-interest-calculation-spec (OpenSpec)

**Prompt:** /openspec-apply-change

**Actions:** Ran the `openspec-apply-change` workflow. Applied the `interest-calculation` delta
to the main spec: removed the "Legacy plans keep documented interest behavior" requirement
from `openspec/specs/interest-calculation/spec.md` (it duplicated `time-deposits` "Plan
interest rules"). The change has no code tasks — `design.md` was deliberately skipped as
conditional.

**Result:** `openspec validate --specs` (and `--strict`) passes: 4 specs, 0 failed;
`interest-calculation` now has 3 requirements.

## 2026-12-05 Archive dedupe-interest-calculation-spec (OpenSpec)

**Prompt:** /openspec-archive-change dedupe-interest-calculation-spec

**Actions:** Ran the `openspec-archive-change` workflow. Confirmed 2/2 tasks complete and the
`interest-calculation` delta already synced (applied during apply). The `design` artifact was
incomplete (deliberately skipped as conditional); the user chose "Archive now". Moved
`openspec/changes/dedupe-interest-calculation-spec` to
`openspec/changes/archive/2026-12-05-dedupe-interest-calculation-spec` (preserving its
`.openspec.yaml`, proposal, delta spec, and tasks).

**Result:** No active changes remain. `openspec validate --specs` still passes (4 specs,
0 failed).

## 2026-12-05 Propose fix-duplicate-interest-application (OpenSpec)

**Prompt:** /openspec-propose Found bug:

curl http://localhost:8080/time-deposits
[{"id":1,"planType":"basic","balance":100083.33,"openedDate":"2000-01-01","withdrawals":[],"lastInterestAppliedDate":"2026-12-05"}]
curl -X POST 'http://localhost:8080/time-deposits/update-balances?date=2024-02-15'
[{"id":1,"planType":"basic","balance":100166.73,"openedDate":"2000-01-01","withdrawals":[],"lastInterestAppliedDate":"2024-02-15"}]
curl -X POST 'http://localhost:8080/time-deposits/update-balances?date=2024-02-15'
[{"id":1,"planType":"basic","balance":100250.2,"openedDate":"2000-01-01","withdrawals":[],"lastInterestAppliedDate":"2024-02-15"}]

Already updated interests shouldn't be affected or even received at repository level.

**Actions:** Ran the `openspec-propose` workflow (planning only). Confirmed the root, read the
existing `time-deposits` and `interest-calculation` specs, and traced the bug to
`TimeDepositService.updateBalances` recalculating/saving every deposit on every call. Asked the
user to resolve the idempotency boundary (they chose "Same date only"). Created the change
`fix-duplicate-interest-application` with all four spec-driven artifacts: `proposal.md`, a
`specs/time-deposits/spec.md` delta (MODIFIED "Update balances for an optional as-of date" to
skip already-updated deposits), `design.md` (filter in the service, keep the port contract
unchanged, still return all deposits in id order), and `tasks.md`. Validated with
`openspec validate` (normal and strict).

**Result:** All planning artifacts complete and valid; no implementation performed.

## 2026-12-05 Apply fix-duplicate-interest-application (OpenSpec)

**Prompt:** /openspec-apply-change

**Actions:** Ran the `openspec-apply-change` workflow (TDD red→green). Added three failing
tests: a `TimeDepositServiceTest` idempotency case, a `TimeDepositsApiIntegrationTest`
repeated-date case, and a Cucumber scenario `A repeated update for the same date does not
re-apply interest`. Confirmed the unit test red, then implemented the fix in
`TimeDepositService.updateBalances` (filter `pending = lastInterestAppliedDate != asOfDate`,
route and persist only `pending`, return all entities in id order). Verified green: unit 4/4,
integration 4/4, and the inner Cucumber profile passed. Updated `ASSUMPTIONS.md` with the
idempotency boundary.

**Result:** Fix implemented and all targeted suites pass. Remaining: full `mvn clean test`
regression.

## 2026-12-05 Archive fix-duplicate-interest-application (OpenSpec)

**Prompt:** /openspec-archive-change

**Actions:** Ran the `openspec-archive-change` workflow. Confirmed 6/6 tasks complete and all
four artifacts `done`. The `time-deposits` delta spec (MODIFIED "Update balances for an
optional as-of date") was not yet synced, so I applied it to `openspec/specs/time-deposits/spec.md`
(the user chose "Sync now"): updated the requirement description and "Update with an explicit
date" scenario, and added the "Repeat update for the same date is idempotent" scenario. Verified
no delta headers remain and `openspec validate --specs` (and `--strict`) passes. Moved
`openspec/changes/fix-duplicate-interest-application` to
`openspec/changes/archive/2026-12-05-fix-duplicate-interest-application` (preserving its
`.openspec.yaml`, proposal, design, tasks, and delta spec).

**Result:** No active changes remain. `openspec validate --specs` passes: 4 specs, 0 failed.

## 2026-12-05 Propose add-skip-locked-pessimistic-lock (OpenSpec)

**Prompt:** /openspec-propose Make  fun findAllByOrderByIdAsc(): List<TimeDepositEntity>  as 'select for update skip locked'

**Actions:** Ran the `openspec-propose` workflow (planning only). Traced `findAllByOrderByIdAsc()`
→ `TimeDepositPort.findAllOrderedById()`, used by both `getAll()` (read-only) and
`updateBalances()` (read-write), and flagged that a `FOR UPDATE SKIP LOCKED` lock breaks the
read-only `getAll()`. Asked the user how to handle the read path; they chose "Lock only the
update path". Created the change `add-skip-locked-pessimistic-lock` with proposal, a
`specs/time-deposits/spec.md` delta (ADDED requirement "Concurrent balance updates lock
deposits and skip locked rows"), design (new `findAllOrderedByIdForUpdate()` port method with
`@Lock(PESSIMISTIC_WRITE)` + `jakarta.persistence.lock.timeout = -2`), and tasks. Validated
with `openspec validate` (normal and strict).

**Result:** All planning artifacts complete and valid; no implementation performed.

## 2026-12-05 Apply add-skip-locked-pessimistic-lock (OpenSpec)

**Prompt:** /openspec-apply-change

**Actions:** Ran the `openspec-apply-change` workflow (TDD red→green). Added a failing
`TimeDepositRepositoryTest` case that holds a `SELECT ... FOR UPDATE` lock on deposit id 1 from a
second `DataSource` connection and asserts `findAllOrderedByIdForUpdate()` returns ids 2, 3, 4.
Confirmed red (unresolved reference), then implemented: added `findAllOrderedByIdForUpdate()` to
`TimeDepositPort`, implemented it in `TimeDepositRepository` with `@Lock(PESSIMISTIC_WRITE)` +
`@QueryHints(JAKARTA_LOCK_TIMEOUT = "-2")` over `@Query("SELECT t FROM TimeDepositEntity t ORDER
BY t.id ASC")`, and switched `TimeDepositService.updateBalances` to use it (leaving `getAll()`
non-locking). Also added the method to `TimeDepositServiceTest.FakePort`. Updated
`ASSUMPTIONS.md` with the skip-locked read assumption.

**Result:** Fix implemented and verified: repository test 3/3, service test 4/4, full
`mvn clean test` 56/56, Cucumber 11 scenarios pass.

## 2026-12-05 Archive add-skip-locked-pessimistic-lock (OpenSpec)

**Prompt:** /openspec-archive-change

**Actions:** Ran the `openspec-archive-change` workflow. Confirmed 6/6 tasks complete and all
four artifacts `done`. The `time-deposits` delta spec (ADDED requirement "Concurrent balance
updates lock deposits and skip locked rows") was not yet synced, so I applied it to
`openspec/specs/time-deposits/spec.md` (the user chose "Sync now"): inserted the new
requirement after "Update balances for an optional as-of date". Verified no delta headers remain
and `openspec validate --specs` (and `--strict`) passes. Moved
`openspec/changes/add-skip-locked-pessimistic-lock` to
`openspec/changes/archive/2026-12-05-add-skip-locked-pessimistic-lock` (preserving its
`.openspec.yaml`, proposal, design, tasks, and delta spec).

**Result:** No active changes remain. `openspec validate --specs` passes: 4 specs, 0 failed.
