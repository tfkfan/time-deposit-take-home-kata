package org.ikigaidigital.errors

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import tools.jackson.module.kotlin.jacksonObjectMapper

class ErrorResponseTest {

    private val mapper = jacksonObjectMapper()

    @Test
    fun `serializes code message and fieldErrors`() {
        val json = mapper.writeValueAsString(
            ErrorResponse(
                code = "VALIDATION_ERROR",
                message = "Validation failed",
                fieldErrors = listOf(FieldError("planType", "must not be blank"))
            )
        )

        val node = mapper.readTree(json)
        assertThat(node.get("code").asString()).isEqualTo("VALIDATION_ERROR")
        assertThat(node.get("message").asString()).isEqualTo("Validation failed")
        assertThat(node.get("fieldErrors").isArray).isTrue()
        assertThat(node.get("fieldErrors").get(0).get("field").asString()).isEqualTo("planType")
        assertThat(node.get("fieldErrors").get(0).get("message").asString()).isEqualTo("must not be blank")
    }

    @Test
    fun `omits null fieldErrors`() {
        val json = mapper.writeValueAsString(
            ErrorResponse(code = "INTERNAL_ERROR", message = "Internal error", fieldErrors = null)
        )

        val node = mapper.readTree(json)
        assertThat(node.get("code").asString()).isEqualTo("INTERNAL_ERROR")
        assertThat(node.get("message").asString()).isEqualTo("Internal error")
        assertThat(node.has("fieldErrors")).isFalse()
    }

    @Test
    fun `omits empty fieldErrors`() {
        val json = mapper.writeValueAsString(
            ErrorResponse(code = "INTERNAL_ERROR", message = "Internal error", fieldErrors = emptyList())
        )

        val node = mapper.readTree(json)
        assertThat(node.has("fieldErrors")).isFalse()
    }
}
