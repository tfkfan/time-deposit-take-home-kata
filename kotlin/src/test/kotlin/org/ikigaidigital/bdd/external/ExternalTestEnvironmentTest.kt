package org.ikigaidigital.bdd.external

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test

class ExternalTestEnvironmentTest {

    @Test
    fun `fails naming every missing variable`() {
        assertThatThrownBy { ExternalTestEnvironment(emptyMap()) }
            .isInstanceOf(IllegalStateException::class.java)
            .hasMessageContaining("TEST_BASE_URL")
            .hasMessageContaining("TEST_DB_URL")
            .hasMessageContaining("TEST_DB_USER")
            .hasMessageContaining("TEST_DB_PASSWORD")
    }

    @Test
    fun `fails naming only the missing variable`() {
        assertThatThrownBy {
            ExternalTestEnvironment(
                mapOf(
                    "TEST_BASE_URL" to "http://localhost:8080",
                    "TEST_DB_URL" to "jdbc:postgresql://localhost:5432/appdb",
                    "TEST_DB_USER" to "postgres"
                )
            )
        }
            .isInstanceOf(IllegalStateException::class.java)
            .hasMessageContaining("TEST_DB_PASSWORD")
            .hasMessageNotContaining("TEST_BASE_URL")
    }

    @Test
    fun `exposes the configured base url`() {
        val environment = ExternalTestEnvironment(
            mapOf(
                "TEST_BASE_URL" to "http://example:1234",
                "TEST_DB_URL" to "jdbc:postgresql://db:5432/appdb",
                "TEST_DB_USER" to "user",
                "TEST_DB_PASSWORD" to "pass"
            )
        )
        assertThat(environment.baseUrl).isEqualTo("http://example:1234")
    }
}
