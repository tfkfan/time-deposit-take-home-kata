# Design

## Context

Spring Boot 4.2.0 / Kotlin 2.2.0 / Java 17 Maven project. The OpenAPI generator
(`kotlin-spring`, `interfaceOnly`, tags mode) emits `org.ikigaidigital.api.TimeDepositsApi`
plus a scaffold `org.ikigaidigital.api.DefaultExceptionHandler` — a `@ControllerAdvice`
that renders errors with `HttpServletResponse.sendError` (no JSON body). The only
parameter that can fail binding today is the optional `date` query parameter
(`@DateTimeFormat(ISO.DATE)`), which produces a `MethodArgumentTypeMismatchException` for a
malformed value. `TimeDepositService.updateBalances` calls `saveAll`, so a real database
integrity failure surfaces as Spring's `DataIntegrityViolationException` wrapping a
PostgreSQL `PSQLException`. See proposal.md for motivation.

## Goals / Non-Goals

**Goals:**

- One `@ControllerAdvice` owns all error rendering and emits a consistent JSON body.
- Every error code, HTTP status, and default message lives in a single dictionary; error
  construction is centralized so no layer builds ad-hoc messages.
- PostgreSQL constraint failures map to specific client errors by SQLState.
- Server faults are always masked to `INTERNAL_ERROR` / `Internal error`.

**Non-Goals:**

- No semantic validation of the `date` value (e.g. rejecting future dates) — only format
  binding errors are in scope.
- No new endpoint; no change to the happy-path controller/service/calculator.
- No error-logging or trace-id infrastructure beyond what the advice needs to log safely.

## Decisions

### 1. Error contract lives in the `errors` package
All new files go under `src/main/kotlin/org/ikigaidigital/errors/`:

- `Dictionary.kt` — an enum `ErrorCode` (the error dictionary) with three properties per
  entry: a stable string `code`, a `message` (the safe default, with `{field}` placeholder
  where the fault is field-specific), and an `HttpStatus`.
- `BusinessException.kt` — an exception carrying an `ErrorCode` plus optional field detail
  and cause. Its companion object provides the static factory constructors (e.g.
  `invalidParameter(field, value)`, `validationFailed(fieldErrors)`, `internal()`,
  `constraint(code)`), so call sites never assemble messages themselves.
- `ErrorResponse.kt` — the JSON payload: `code`, `message`, and an optional
  `fieldErrors: List<FieldError>` (`field` + `message`) for validation faults.
- `GlobalExceptionHandler.kt` — the `@ControllerAdvice` that maps exceptions to
  `ErrorResponse`.

Alternative: spread these across `api`/`shared`. Rejected — the user asked for
`errors/Dictionary.kt` and centralization; co-locating construction and rendering in
one package keeps the error contract in a single place.

### 2. The dictionary is the single source of truth
`ErrorCode` enumerates at least: `INVALID_PARAMETER` (400), `MISSING_PARAMETER` (400),
`MISSING_HEADER` (400), `VALIDATION_ERROR` (400), `MALFORMED_BODY` (400),
`CONSTRAINT_UNIQUE_VIOLATION` (409), `CONSTRAINT_FOREIGN_KEY_VIOLATION` (409),
`CONSTRAINT_NOT_NULL_VIOLATION` (400), `CONSTRAINT_CHECK_VIOLATION` (400), and
`INTERNAL_ERROR` (500, message `Internal error`). Status + message are read from the enum,
never re-typed at throw sites. `BusinessException` factories are the only way to build an
app-level error; the advice renders `BusinessException` from the same enum.

### 3. One ordered advice supersedes the generated handler
`GlobalExceptionHandler` is annotated `@Order(Ordered.HIGHEST_PRECEDENCE)` and registers a
catch-all `Exception` handler. Spring consults advice in order and returns the first advice
with a matching handler, so our advice — with its catch-all — is always selected and the
generated `DefaultExceptionHandler` (and its `sendError` rendering) becomes unreachable.
This avoids editing generated sources and avoids a build config change.

Alternative: suppress `Exceptions.kt` via `openapi/.openapi-generator-ignore` +
`ignoreFileOverride`. Rejected — it adds generator config churn for no behavioural gain
once our ordered advice wins.

### 4. Handler coverage (client faults name the field, server faults are masked)
The advice handles, in specificity order:

- `BusinessException` → its `ErrorCode` status + message (+ `fieldErrors`).
- `MethodArgumentTypeMismatchException` → 400 `INVALID_PARAMETER`, message names the
  parameter and rejected value.
- `MissingServletRequestParameterException` → 400 `MISSING_PARAMETER`, names the parameter.
- `MissingRequestHeaderException` → 400 `MISSING_HEADER`, names the header.
- `ConstraintViolationException` → 400 `VALIDATION_ERROR`, `fieldErrors` from the violated
  property paths and messages.
- `MethodArgumentNotValidException` / `BindException` → 400 `VALIDATION_ERROR`,
  `fieldErrors` from binding/field errors.
- `HttpMessageNotReadableException` → 400 `MALFORMED_BODY`.
- `DataIntegrityViolationException` → decision 5.
- `Exception` (catch-all) → 500 `INTERNAL_ERROR` / `Internal error`.

The catch-all logs the exception server-side (for operators) but never includes its message
in the response. There are currently no required params/headers, so the `MISSING_*`
handlers are defensive and cover any future contract change.

### 5. PostgreSQL integrity failures map by SQLState
For `DataIntegrityViolationException`, walk the cause chain to
`org.postgresql.util.PSQLException` and read its SQLState (and, when present,
`serverErrorMessage.constraint`/`column` for the detail):

- `23505` unique_violation → 409 `CONSTRAINT_UNIQUE_VIOLATION`
- `23503` foreign_key_violation → 409 `CONSTRAINT_FOREIGN_KEY_VIOLATION`
- `23502` not_null_violation → 400 `CONSTRAINT_NOT_NULL_VIOLATION`
- `23514` check_violation → 400 `CONSTRAINT_CHECK_VIOLATION`
- anything else (or no `PSQLException`) → 500 `INTERNAL_ERROR`

Only the mapped, sanitised message is returned — never the raw PostgreSQL message. The
parsing lives in a small internal helper so it is unit-testable without a database.

Alternative: rely on Spring's `SQLExceptionTranslator` / vendor codes. Rejected — we need
the specific SQLState-to-client-code mapping and a sanitised message, which the translator
does not provide.

### 6. OpenAPI documents the error contract
`openapi/api.yaml` gains an `Error` schema (`code`, `message`, optional `fieldErrors`) and
adds 400/409/500 responses to the two operations. With `interfaceOnly=true` this changes
only annotations and adds an `Error` model class — no controller signature change, so the
generated interface stays the source of truth.

### 7. Testing strategy (red → green)
- Advice unit tests (no container): build `BusinessException`s from each factory and assert
  code/status/message; assert the catch-all masks a `RuntimeException("sensitive detail")`
  to `Internal error`; assert `DataIntegrityViolationException` wrapping a `PSQLException`
  with each SQLState maps to the right client error. `PSQLException` is constructible with a
  `PSQLState`, keeping these tests database-free.
- Integration test (existing `AutoConfigureMockMvc` + Testcontainers setup): assert a
  malformed `date` returns 400 with the JSON body and no stack trace, and that the two
  happy-path endpoints still return literal values unchanged.

## Risks / Trade-offs

- [Two `@ControllerAdvice`s could clash] → our advice is `@Order(HIGHEST_PRECEDENCE)` and
  owns a catch-all, so it is always selected first; a unit test asserts it wins.
- [PostgreSQL message could still leak through an unmapped cause] → the response is built
  exclusively from `ErrorCode` values, never from exception text; the catch-all returns a
  fixed string.
- [`saveAll` currently never violates constraints, so the DB path is hard to exercise
  end-to-end] → cover the SQLState mapping with direct `PSQLException` unit tests, and add a
  repository-level Testcontainers test for a duplicate primary key to prove the exception
  chain reaches the advice as expected.
- [JSON body shape changes the client contract] → introduce `ErrorResponse` now and
  document it in the OpenAPI spec so clients can rely on `code`/`message`.

## Migration Plan

- Deploy is a normal build + restart (`mvn test` then the existing image/run scripts); no
  data or schema migration.
- Rollback: revert the commit — the previous `sendError`-style responses return. Error
  bodies are additive (new 4xx/5xx JSON shape) and the happy path is unchanged.

## Open Questions

None — the error shape, code vocabulary, HTTP statuses, and SQLState mapping are resolved
above and recorded in the specs.
