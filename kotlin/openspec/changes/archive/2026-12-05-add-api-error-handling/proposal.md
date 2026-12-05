# Proposal

## Why

The API currently surfaces failures through Spring's defaults: an invalid `date` value,
a validation violation, or a database constraint failure either leaks internal detail
(stack traces, driver messages, component names) or returns an inconsistent, non-JSON body.
Client mistakes (a malformed date, a missing field) are not explained, and unexpected
errors can expose sensitive information. The service needs one central, predictable error
contract so faults are reported with a code and a safe message only.

## What Changes

- Add a central Spring `@ControllerAdvice` that converts every failure into a structured
  JSON error body carrying an error `code` and a `message` (plus optional field details),
  replacing the generated `DefaultExceptionHandler`'s `sendError` behaviour.
- Represent client faults explicitly: malformed/missing request parameters and headers and
  bean-validation violations are reported by naming the offending field/parameter and
  returning HTTP 400.
- Represent server faults safely: HTTP 500 with the code `INTERNAL_ERROR` and the message
  `Internal error` only — never a stack trace, exception message, or component name.
- Wrap database integrity failures (unique constraint, foreign key, not-null, check) by
  parsing the PostgreSQL exception's SQLState and server message into specific client
  errors (409/400), instead of leaking driver output.
- Centralise error construction in `errors/Dictionary.kt` (an enum of every error
  code with its HTTP status and default message) and a `BusinessException` type with static
  factory constructors, so no layer builds ad-hoc error messages.
- Document the error responses in `openapi/api.yaml` (an `Error` schema and 400/409/500
  responses) so the contract remains OpenAPI-first.
- Add unit and integration tests proving the error contract (codes, messages, statuses) and
  that no stack trace or internal detail is exposed.

## Capabilities

### New Capabilities

- `api-error-handling`: the externally observable error contract of the REST API — the JSON
  error shape, how client validation faults are represented, how server faults are masked,
  and how database constraint failures are translated to client errors.

### Modified Capabilities

<!-- none — the time-deposits happy-path behaviour is unchanged -->

## Impact

- **API**: `openapi/api.yaml` gains an `Error` schema and error responses on the two
  existing operations; the generated controller interface is unaffected.
- **Source**: new `errors/Dictionary.kt`, `errors/BusinessException.kt`,
  `errors/ErrorResponse.kt`, and `errors/GlobalExceptionHandler.kt`; the
  `api` controller and `service` layer may throw `BusinessException` where a fault must be
  reported.
- **Config**: no `application.yml` change expected.
- **Tests**: new advice unit tests (error mapping, DB SQLState parsing, masking) and a
  MockMvc integration test for malformed input and server-error masking.
- **Docs**: `ASSUMPTIONS.md` (remove the now-stale "invalid input not handled" note),
  `AI_USAGE.md`.
- **Non-goal**: `TimeDepositCalculator.updateBalance`, `TimeDeposit.kt`, the two happy-path
  endpoints, and their existing literal-value tests stay unchanged.
