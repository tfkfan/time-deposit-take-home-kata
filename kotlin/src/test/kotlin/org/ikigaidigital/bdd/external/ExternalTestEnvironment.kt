package org.ikigaidigital.bdd.external

import org.ikigaidigital.bdd.TestEnvironment
import java.sql.DriverManager

class ExternalTestEnvironment(
    private val environment: Map<String, String> = System.getenv()
) : TestEnvironment {

    private val values: Map<String, String> = readValues()

    override val baseUrl: String = values.getValue("TEST_BASE_URL")

    override fun openConnection(): java.sql.Connection =
        DriverManager.getConnection(
            values.getValue("TEST_DB_URL"),
            values.getValue("TEST_DB_USER"),
            values.getValue("TEST_DB_PASSWORD")
        )

    private fun readValues(): Map<String, String> {
        val missing = REQUIRED.filter { environment[it] == null }
        if (missing.isNotEmpty()) {
            throw IllegalStateException(
                "Missing required environment variables: ${missing.joinToString(", ")}"
            )
        }
        return REQUIRED.associateWith { environment.getValue(it) }
    }

    private companion object {
        val REQUIRED = listOf("TEST_BASE_URL", "TEST_DB_URL", "TEST_DB_USER", "TEST_DB_PASSWORD")
    }
}
