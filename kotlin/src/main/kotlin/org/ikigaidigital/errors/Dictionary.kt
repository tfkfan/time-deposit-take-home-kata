package org.ikigaidigital.errors

import org.springframework.http.HttpStatus

enum class ErrorCode(
    val code: String,
    val message: String,
    val status: HttpStatus
) {
    INVALID_PARAMETER(
        "INVALID_PARAMETER",
        "Invalid value for parameter '{field}'",
        HttpStatus.BAD_REQUEST
    ),
    MISSING_PARAMETER(
        "MISSING_PARAMETER",
        "Missing required parameter '{field}'",
        HttpStatus.BAD_REQUEST
    ),
    MISSING_HEADER(
        "MISSING_HEADER",
        "Missing required header '{field}'",
        HttpStatus.BAD_REQUEST
    ),
    VALIDATION_ERROR(
        "VALIDATION_ERROR",
        "Validation failed",
        HttpStatus.BAD_REQUEST
    ),
    MALFORMED_BODY(
        "MALFORMED_BODY",
        "Malformed request body",
        HttpStatus.BAD_REQUEST
    ),
    CONSTRAINT_UNIQUE_VIOLATION(
        "CONSTRAINT_UNIQUE_VIOLATION",
        "Unique constraint violation",
        HttpStatus.CONFLICT
    ),
    CONSTRAINT_FOREIGN_KEY_VIOLATION(
        "CONSTRAINT_FOREIGN_KEY_VIOLATION",
        "Foreign key constraint violation",
        HttpStatus.CONFLICT
    ),
    CONSTRAINT_NOT_NULL_VIOLATION(
        "CONSTRAINT_NOT_NULL_VIOLATION",
        "Not-null constraint violation",
        HttpStatus.BAD_REQUEST
    ),
    CONSTRAINT_CHECK_VIOLATION(
        "CONSTRAINT_CHECK_VIOLATION",
        "Check constraint violation",
        HttpStatus.BAD_REQUEST
    ),
    INTERNAL_ERROR(
        "INTERNAL_ERROR",
        "Internal error",
        HttpStatus.INTERNAL_SERVER_ERROR
    )
}
