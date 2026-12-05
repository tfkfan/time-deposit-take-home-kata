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
