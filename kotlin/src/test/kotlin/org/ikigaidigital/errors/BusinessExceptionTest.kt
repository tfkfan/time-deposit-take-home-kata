package org.ikigaidigital.errors

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus

class BusinessExceptionTest {

    @Test
    fun `invalidParameter names the offending field`() {
        val ex = BusinessException.invalidParameter("date")
        assertThat(ex.code).isEqualTo("INVALID_PARAMETER")
        assertThat(ex.message).isEqualTo("Invalid value for parameter 'date'")
        assertThat(ex.status).isEqualTo(HttpStatus.BAD_REQUEST)
        assertThat(ex.fieldErrors).isEmpty()
    }

    @Test
    fun `missingParameter names the missing parameter`() {
        val ex = BusinessException.missingParameter("date")
        assertThat(ex.code).isEqualTo("MISSING_PARAMETER")
        assertThat(ex.message).isEqualTo("Missing required parameter 'date'")
        assertThat(ex.status).isEqualTo(HttpStatus.BAD_REQUEST)
    }

    @Test
    fun `missingHeader names the missing header`() {
        val ex = BusinessException.missingHeader("X-Trace")
        assertThat(ex.code).isEqualTo("MISSING_HEADER")
        assertThat(ex.message).isEqualTo("Missing required header 'X-Trace'")
        assertThat(ex.status).isEqualTo(HttpStatus.BAD_REQUEST)
    }

    @Test
    fun `validationFailed carries field errors`() {
        val ex = BusinessException.validationFailed(listOf(FieldError("planType", "must not be blank")))
        assertThat(ex.code).isEqualTo("VALIDATION_ERROR")
        assertThat(ex.message).isEqualTo("Validation failed")
        assertThat(ex.status).isEqualTo(HttpStatus.BAD_REQUEST)
        assertThat(ex.fieldErrors).containsExactly(FieldError("planType", "must not be blank"))
    }

    @Test
    fun `malformedBody reports a malformed request body`() {
        val ex = BusinessException.malformedBody()
        assertThat(ex.code).isEqualTo("MALFORMED_BODY")
        assertThat(ex.message).isEqualTo("Malformed request body")
        assertThat(ex.status).isEqualTo(HttpStatus.BAD_REQUEST)
    }

    @Test
    fun `constraint yields the given error code`() {
        val ex = BusinessException.constraint(ErrorCode.CONSTRAINT_UNIQUE_VIOLATION)
        assertThat(ex.code).isEqualTo("CONSTRAINT_UNIQUE_VIOLATION")
        assertThat(ex.message).isEqualTo("Unique constraint violation")
        assertThat(ex.status).isEqualTo(HttpStatus.CONFLICT)
    }

    @Test
    fun `internal masks any detail`() {
        val ex = BusinessException.internal(RuntimeException("sensitive detail"))
        assertThat(ex.code).isEqualTo("INTERNAL_ERROR")
        assertThat(ex.message).isEqualTo("Internal error")
        assertThat(ex.status).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR)
    }
}
