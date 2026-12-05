package org.ikigaidigital.errors

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class DictionaryTest {

    @Test
    fun `every entry has a non-blank code non-blank message and an error status`() {
        for (entry in ErrorCode.entries) {
            assertThat(entry.code).isNotBlank()
            assertThat(entry.message).isNotBlank()
            assertThat(entry.status).isNotNull()
            assertThat(entry.status.isError).isTrue()
        }
    }

    @Test
    fun `internal error uses the safe masked values`() {
        assertThat(ErrorCode.INTERNAL_ERROR.code).isEqualTo("INTERNAL_ERROR")
        assertThat(ErrorCode.INTERNAL_ERROR.message).isEqualTo("Internal error")
        assertThat(ErrorCode.INTERNAL_ERROR.status.value()).isEqualTo(500)
    }

    @Test
    fun `constraint entries carry the agreed http status`() {
        assertThat(ErrorCode.CONSTRAINT_UNIQUE_VIOLATION.status.value()).isEqualTo(409)
        assertThat(ErrorCode.CONSTRAINT_FOREIGN_KEY_VIOLATION.status.value()).isEqualTo(409)
        assertThat(ErrorCode.CONSTRAINT_NOT_NULL_VIOLATION.status.value()).isEqualTo(400)
        assertThat(ErrorCode.CONSTRAINT_CHECK_VIOLATION.status.value()).isEqualTo(400)
    }
}
