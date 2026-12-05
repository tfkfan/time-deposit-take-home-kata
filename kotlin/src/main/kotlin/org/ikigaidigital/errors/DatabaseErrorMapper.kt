package org.ikigaidigital.errors

import org.postgresql.util.PSQLException
import org.springframework.dao.DataIntegrityViolationException

object DatabaseErrorMapper {

    fun toErrorCode(ex: DataIntegrityViolationException): ErrorCode {
        var current: Throwable? = ex
        while (current != null) {
            if (current is PSQLException) {
                return when (current.sqlState) {
                    "23505" -> ErrorCode.CONSTRAINT_UNIQUE_VIOLATION
                    "23503" -> ErrorCode.CONSTRAINT_FOREIGN_KEY_VIOLATION
                    "23502" -> ErrorCode.CONSTRAINT_NOT_NULL_VIOLATION
                    "23514" -> ErrorCode.CONSTRAINT_CHECK_VIOLATION
                    else -> ErrorCode.INTERNAL_ERROR
                }
            }
            current = current.cause
        }
        return ErrorCode.INTERNAL_ERROR
    }
}
