package org.ikigaidigital.configuration

import org.assertj.core.api.Assertions.assertThat
import org.ikigaidigital.errors.DatabaseErrorMapper
import org.ikigaidigital.errors.ErrorCode
import org.junit.jupiter.api.Test
import org.postgresql.util.PSQLException
import org.postgresql.util.PSQLState
import org.springframework.dao.DataIntegrityViolationException

class ErrorMappingTest {

    @Test
    fun `unique violation maps to conflict`() {
        val ex = DataIntegrityViolationException("dup", PSQLException("dup", PSQLState.UNIQUE_VIOLATION))
        val code = DatabaseErrorMapper.toErrorCode(ex)
        assertThat(code.code).isEqualTo("CONSTRAINT_UNIQUE_VIOLATION")
        assertThat(code.message).isEqualTo("Unique constraint violation")
        assertThat(code.status.value()).isEqualTo(409)
    }

    @Test
    fun `foreign key violation maps to conflict`() {
        val ex = DataIntegrityViolationException("fk", PSQLException("fk", PSQLState.FOREIGN_KEY_VIOLATION))
        assertThat(DatabaseErrorMapper.toErrorCode(ex)).isEqualTo(ErrorCode.CONSTRAINT_FOREIGN_KEY_VIOLATION)
    }

    @Test
    fun `not-null violation maps to bad request`() {
        val ex = DataIntegrityViolationException("nn", PSQLException("nn", PSQLState.NOT_NULL_VIOLATION))
        assertThat(DatabaseErrorMapper.toErrorCode(ex)).isEqualTo(ErrorCode.CONSTRAINT_NOT_NULL_VIOLATION)
    }

    @Test
    fun `check violation maps to bad request`() {
        val ex = DataIntegrityViolationException("ck", PSQLException("ck", PSQLState.CHECK_VIOLATION))
        assertThat(DatabaseErrorMapper.toErrorCode(ex)).isEqualTo(ErrorCode.CONSTRAINT_CHECK_VIOLATION)
    }

    @Test
    fun `unknown sql state maps to internal error`() {
        val ex = DataIntegrityViolationException("other", PSQLException("other", PSQLState.UNKNOWN_STATE))
        assertThat(DatabaseErrorMapper.toErrorCode(ex)).isEqualTo(ErrorCode.INTERNAL_ERROR)
    }

    @Test
    fun `non-psql cause maps to internal error`() {
        val ex = DataIntegrityViolationException("other", RuntimeException("boom"))
        assertThat(DatabaseErrorMapper.toErrorCode(ex)).isEqualTo(ErrorCode.INTERNAL_ERROR)
    }
}
