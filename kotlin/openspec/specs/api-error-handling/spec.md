# api-error-handling Specification

## Purpose

Defines the error contract of the REST API: a single structured error body, client faults
that name the missing or malformed field, masked server faults, and database constraint
failures translated into specific client errors.

## Requirements

### Requirement: Structured error body
Every failed request SHALL return a JSON body with an error `code` and a human-readable
`message`; validation failures MAY additionally carry per-field details.

#### Scenario: Failure returns a JSON error body
- **WHEN** any request fails
- **THEN** the response body is JSON containing a `code` and a `message`

### Requirement: Client validation faults are explained
A client fault SHALL be reported with HTTP 400 and a message that names the offending
field, parameter, or header so the client can correct it.

#### Scenario: Malformed date value
- **WHEN** a client updates balances with a `date` that is not a valid ISO date
- **THEN** the response is HTTP 400 with a code for an invalid parameter and a message that names the `date` parameter

#### Scenario: Missing required parameter or header
- **WHEN** a client omits a required request parameter or header
- **THEN** the response is HTTP 400 with a message that names the missing parameter or header

#### Scenario: Constraint validation violation
- **WHEN** a request fails parameter or body validation
- **THEN** the response is HTTP 400 listing the invalid field or fields

### Requirement: Server faults are masked
An unexpected server fault SHALL be reported with HTTP 500, the code `INTERNAL_ERROR`, and
the message `Internal error` only.

#### Scenario: Unexpected exception
- **WHEN** an unexpected exception occurs while handling a request
- **THEN** the response is HTTP 500 with `code` equal to `INTERNAL_ERROR` and `message` equal to `Internal error`

#### Scenario: No internal detail is exposed
- **WHEN** a server fault occurs
- **THEN** the response body contains no stack trace, exception or class names, SQL text, or file paths

### Requirement: Database constraint failures become client errors
A database integrity failure SHALL be translated into a specific client error identifying
the kind of violation instead of being surfaced as an internal error.

#### Scenario: Unique constraint violation
- **WHEN** the database rejects an operation with a unique-constraint violation
- **THEN** the response is HTTP 409 with a code for a unique-constraint violation

#### Scenario: Foreign key violation
- **WHEN** the database rejects an operation with a foreign-key violation
- **THEN** the response is HTTP 409 with a code for a foreign-key violation

#### Scenario: Not-null violation
- **WHEN** the database rejects an operation with a not-null violation
- **THEN** the response is HTTP 400 with a code for a not-null violation

#### Scenario: Check constraint violation
- **WHEN** the database rejects an operation with a check-constraint violation
- **THEN** the response is HTTP 400 with a code for a check-constraint violation

#### Scenario: Unrecognised database failure
- **WHEN** the database fails for any reason other than the constraint violations above
- **THEN** the response is HTTP 500 with `code` equal to `INTERNAL_ERROR` and `message` equal to `Internal error`
