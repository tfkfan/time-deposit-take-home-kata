# Design

## Context

The BDD suite is a black-box test: `TimeDepositStepDefinitions` drives the app over HTTP
(`http://localhost:8080`) and seeds/resets PostgreSQL over JDBC
(`jdbc:postgresql://localhost:5432/appdb`, user/password `postgres`), with both values
hard-coded. A single `CucumberRunner` (glue `org.ikigaidigital.bdd`) is wired to the
`cucumber` Maven profile, whose surefire config includes only `**/CucumberRunner.*`; it only
passes against a pre-started dev cluster. The JUnit integration/repository tests already use
the inner-Testcontainers pattern via `AbstractPostgresIntegrationTest`
(`@SpringBootTest(RANDOM_PORT)` + `@Testcontainers` + `@ServiceConnection` PostgreSQL).
`cucumber-java` and `cucumber-junit-platform-engine` are already on the test classpath;
`cucumber-spring` is not. See proposal.md for motivation.

## Goals / Non-Goals

**Goals:**

- Run the *same* `.feature` scenarios under two profiles: inner (self-contained
  Testcontainers) and external (environment-driven datasource), with no hard-coded
  host/port/credentials in either mode.
- Provide `run-tests.sh` as the single entry point, defaulting to the self-contained run and
  offering an explicit external integration-testing call.

**Non-Goals:**

- No change to the `.feature` scenario text, the product spec (`time-deposits`), the two REST
  endpoints, or `TimeDepositCalculator.updateBalance`.
- No external-mode variant of the JUnit integration/repository tests: "external integration
  testing" in this change means the external Cucumber profile (full-stack over HTTP + JDBC).
- No environment orchestration: `run-tests.sh` does not start or stop external clusters; the
  external target is assumed already reachable.

## Decisions

### 1. Two Maven profiles: `cucumber` (inner) and `cucumber-external` (external)

Repurpose the existing `cucumber` profile as the **inner** profile and add a new
`cucumber-external` profile. Each profile configures surefire to include only its own runner
(`**/CucumberInnerRunner.*` vs `**/CucumberExternalRunner.*`), so a plain `mvn test` never
accidentally runs the external suite. The inner profile also needs the `cucumber-spring`
dependency available — added at test scope, version aligned to `${cucumber.version}` (8.1.0).

Alternative: keep `cucumber` as external (today's behaviour) and add `cucumber-inner` —
rejected because a self-contained default is the more useful convention and matches the
"inner testcontainers" being the primary profile in the request.

### 2. Shared step-definition base + two glue packages (inheritance)

Keep the actual Given/When/Then logic in one place and select the environment per profile:

- `org.ikigaidigital.bdd.TimeDepositStepDefinitions` — an `open` base class holding all
  `@Given/@When/@Then` methods and the `@Before` reset hook, depending on a
  `TestEnvironment` supplied by its constructor. It no longer knows any host/port/credentials.
- `org.ikigaidigital.bdd.inner` — inner glue: a concrete `@Component` subclass wired by
  `cucumber-spring`, plus the `@CucumberContextConfiguration` Spring Boot test context.
- `org.ikigaidigital.bdd.external` — external glue: a concrete no-arg subclass that builds an
  `ExternalTestEnvironment` from environment variables (plain `cucumber-java`, no Spring).

Each runner lists only its own glue package. Cucumber scans a glue class and its superclass
hierarchy for step annotations, so the inherited step methods are discovered without
registering the abstract base directly (which would fail instantiation).

Alternative: two fully separate step-definition classes (duplicated step methods) — rejected
for maintenance; alternative of a single class with both a no-arg and an `@Autowired`
constructor — rejected as fragile and harder to read.

### 3. `TestEnvironment` abstraction

```kotlin
interface TestEnvironment {
    val baseUrl: String
    fun openConnection(): java.sql.Connection
}
```

Step methods use `environment.baseUrl` for HTTP and `environment.openConnection()` for the
seed/reset SQL. This keeps the scenario semantics identical while swapping only the target.

- `SpringTestEnvironment` (inner): `baseUrl = "http://localhost:$localServerPort"` and
  `openConnection()` delegates to the Testcontainers-backed `DataSource`.
- `ExternalTestEnvironment` (external): reads `TEST_BASE_URL`, `TEST_DB_URL`, `TEST_DB_USER`,
  `TEST_DB_PASSWORD` and opens a `DriverManager` connection.

### 4. Inner wiring: `cucumber-spring` + in-process app + Testcontainers

`InnerCucumberContextConfiguration` is annotated `@CucumberContextConfiguration` +
`@SpringBootTest(webEnvironment = RANDOM_PORT)` + `@Testcontainers`, holding a
`@Container @ServiceConnection` `PostgreSQLContainer` — the same pattern already proven by
`AbstractPostgresIntegrationTest`. It exposes a `SpringTestEnvironment` bean (port from
`@LocalServerPort`, datasource injected). The app boots in-process on a random port; Flyway
migrates the container DB at startup. `cucumber.glue` = `org.ikigaidigital.bdd.inner`;
cucumber's Spring object factory instantiates the step-definition subclass as a bean.

### 5. External wiring: `TEST_*` environment variables, no silent defaults

`ExternalTestEnvironment` reads the four `TEST_*` variables and, if any is missing, throws a
message listing exactly which are unset (fail fast). No hard-coded fallbacks: this makes the
suite explicitly prod/stage/dev-ready (the caller points it at the target environment) and
prevents accidentally running against the wrong database. `run-tests.sh --external` performs
the same validation up front before invoking Maven, for a clearer failure.

### 6. `run-tests.sh`

A bash script (executable, `set -euo pipefail`, same `SCRIPT_DIR` convention as the existing
`run*.sh`) with two modes:

- `./run-tests.sh` (default): `mvn test` (unit + inner-Testcontainers JUnit integration)
  then `mvn -Pcucumber test` (inner Cucumber). Fully self-contained, no external cluster.
- `./run-tests.sh --external`: validate `TEST_BASE_URL`, `TEST_DB_URL`, `TEST_DB_USER`,
  `TEST_DB_PASSWORD` are set (clear error otherwise), then `mvn -Pcucumber-external test`.

This is the "external integration testing call" requested. The script documents its usage in
`--help` output rather than adding endpoints or touching `README.md`.

### 7. `.feature` files stay untouched

Both runners keep `@SelectClasspathResource("features")`; scenario text is the single source
of intent and identical across profiles. Only the glue differs.

## Risks / Trade-offs

- [Cucumber does not resolve inherited step methods across packages] → verify early during
  implementation; fallback is to move the concrete subclasses into the same package as the
  base and select the environment via a `TestEnvironment` bean/object per runner, or (last
  resort) duplicate the step methods.
- [Spring Boot 4 + `cucumber-spring` 8.1.0 compatibility] → `cucumber-spring` is a small
  object-factory bridge; align its version to `${cucumber.version}` and verify the context
  boots in-process the same way `AbstractPostgresIntegrationTest` already does.
- [Two glue packages both instantiating the base class] → keep the base `open`/abstract and
  never list its package in `cucumber.glue`; only the two concrete subpackages are glued.
- [External suite touching a shared prod/stage database] → the `@Before` reset deletes and
  re-seeds rows by known ids, which is destructive. Mitigation: document clearly that the
  external target is a disposable/non-production-like database, and prefer running it against
  dev/stage, not prod; the missing-vars fail-fast reduces accidental targets.
- [Inner `@Before` reset also wipes the seeded demo rows] → acceptable: the reset hook runs
  before each scenario and the scenario's Given steps re-seed exactly what it needs, matching
  the current behaviour.

## Migration Plan

- Repurpose the `cucumber` profile and add `cucumber-external` + `cucumber-spring` in
  `pom.xml`; no schema/data migration.
- Replace `CucumberRunner` with the two runners and move the step logic into the shared base
  with its two environment subclasses. Delete the hard-coded host/port/credentials.
- Update `ASSUMPTIONS.md` to remove the "Cucumber depends on a running dev cluster"
  assumption (now solved) and record the new external-mode prerequisites.
- Add `run-tests.sh` (executable). Default run stays self-contained; the external call is
  opt-in via `--external`.
- Rollback: revert the commit; `pom.xml` profile changes and the runner/step refactor are the
  only moving parts and revert cleanly.

## Open Questions

None — profile names, environment-variable names, the inheritance-based glue split, and the
`run-tests.sh` interface are all resolved above.
