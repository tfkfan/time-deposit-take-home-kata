# Tasks

## 1. Error contract model

- [x] 1.1 Add `errors/Dictionary.kt` — an `ErrorCode` enum with `code`, `message`, and `HttpStatus` for every error in the spec (client, database-constraint, and `INTERNAL_ERROR`). Verify a `DictionaryTest` fails first (enum absent), then passes asserting every entry has a non-blank code, non-blank message, and a status.
- [x] 1.2 Add `errors/BusinessException.kt` — an exception wrapping an `ErrorCode` with optional field detail, and companion-object static factory constructors so error construction is centralized. Verify a `BusinessExceptionTest` asserts each factory yields the expected `code`, `message`, and `HttpStatus`.
- [x] 1.3 Add `errors/ErrorResponse.kt` — the JSON payload (`code`, `message`, optional `fieldErrors`). Verify a serialization test asserts the fields serialize as `code`, `message`, and `fieldErrors` and that null/empty `fieldErrors` is omitted.

## 2. Global exception handler

- [x] 2.1 Add `errors/GlobalExceptionHandler.kt` — a `@ControllerAdvice` ordered `Ordered.HIGHEST_PRECEDENCE` that renders every error as `ErrorResponse`. Verify an advice unit test (MockMvc standalone setup) covers `BusinessException`, `MethodArgumentTypeMismatchException` (names the parameter), `MissingServletRequestParameterException` (names the parameter), `MissingRequestHeaderException` (names the header), `ConstraintViolationException`, `MethodArgumentNotValidException`, `HttpMessageNotReadableException`, and a catch-all `Exception`.

## 3. Database error mapping

- [x] 3.1 Implement SQLState parsing inside the handler (or a small `configuration` helper): unwrap `DataIntegrityViolationException` to `org.postgresql.util.PSQLException` and map `23505`→409 unique, `23503`→409 foreign-key, `23502`→400 not-null, `23514`→400 check, anything else→500 `INTERNAL_ERROR`. Verify an `ErrorMappingTest` constructs a `PSQLException` per SQLState and asserts the resulting code/status/message; assert a non-PSQL or unknown-SQLState cause maps to `INTERNAL_ERROR` / `Internal error`.
- [x] 3.2 Add a Testcontainers repository test that inserts a duplicate primary key and verifies the resulting `DataIntegrityViolationException` has `PSQLException` (SQLState `23505`) as its most-specific cause, proving the real chain reaches the advice as designed. Verify the test passes against the PostgreSQL container.

## 4. OpenAPI contract

- [x] 4.1 Add an `Error` schema (`code`, `message`, optional `fieldErrors`) and 400/409/500 responses to the two operations in `openapi/api.yaml`. Verify `mvn generate-sources` emits the `Error` model and the updated response annotations while leaving `TimeDepositsApi` method signatures unchanged, and the module compiles.

## 5. Integration and regression

- [x] 5.1 Add a MockMvc integration test (extending `AbstractPostgresIntegrationTest`) asserting a malformed `date` returns 400 with the JSON body naming `date` and no stack trace, and that a forced server fault returns 500 with `code` `INTERNAL_ERROR` and `message` `Internal error`. Verify it passes alongside the existing endpoint tests.
- [x] 5.2 Run the full `mvn test` from `kotlin/` and confirm the existing happy-path integration tests and `TimeDepositCalculatorTest` still assert the same literal values, proving results are unchanged.

## 6. Process and docs

- [x] 6.1 Update `ASSUMPTIONS.md`: remove/replace the now-stale "invalid input ... not handled" note and record any new assumptions from this change. Verify the file no longer claims validation is out of scope where it is now handled.
- [x] 6.2 Append this change's `AI_USAGE.md` entry (prompt, actions, result) in chronological order. Verify the new entry is at the bottom.
- [x] 6.3 Commit atomically and regenerate `CHANGELOG.md` (`mvn semantic-gitlog:changelog`). Verify the tree is clean; if the outer `.git` is read-only, record the outstanding commit in `ASSUMPTIONS.md` instead.

## Workflow follow-up

- Archive the change after the project's review requirements are satisfied.
