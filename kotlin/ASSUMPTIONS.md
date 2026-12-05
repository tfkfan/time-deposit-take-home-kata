# Assumptions

Open problems and potential issues remaining after implementation.

## Read-only git repository
- The repo's `.git` lives outside the writable workspace and is read-only, so `git commit`
  and `git tag` could not be run. The atomic-commit and SemVer/changelog steps (tasks 6.1
  and 6.2) are therefore still outstanding.

## Spring Boot 4.2.0 has no Flyway auto-configuration
- Spring Boot 4 removed Flyway's auto-configuration, so migrations do not run at startup by
  default. A manual `FlywayConfiguration` bootstrap runs Flyway before JPA schema
  validation; this is a divergence from the standard Spring Boot 3 setup and could break on
  a future Flyway upgrade.

## TestRestTemplate is not on the classpath
- Spring Boot 4.2.0 moved `TestRestTemplate` into a module (`spring-boot-restclient`) that
  is not a dependency here, so the endpoint integration test uses in-process MockMvc rather
  than a real HTTP client. The design's "call both endpoints over HTTP" is therefore not
  literally exercised.

## Testcontainers requires pre-pulled images
- The integration tests pin `postgres:17`. In this offline environment Docker Hub pulls
  fail (expired token) and Testcontainers' `ryuk` reaper image is unavailable, so the tests
  must be run with `TESTCONTAINERS_RYUK_DISABLED=true`.

## Double money in the domain, NUMERIC(19,2) in the database
- The unchanged calculator uses `Double`, while the schema stores `NUMERIC(19,2)`. The
  mapper round-trips via `BigDecimal.valueOf`/`toDouble`, and literal-value tests guard the
  cents, but any future code that does arithmetic on `Double` balances could reintroduce
  rounding drift.

## Invalid input and unknown plan types are not handled
- Per the brief, validation and unknown-plan handling are out of scope: the API does not
  validate dates or plan types, and unknown plans silently earn nothing.

## Cucumber scenarios depend on a running dev cluster
- The BDD suite talks to a running app plus Postgres over HTTP/JDBC and is excluded from the
  default `mvn test`; `mvn -Pcucumber test` only passes when `./deploy-cluster.sh up` (or an
  equivalent) has been started first.
