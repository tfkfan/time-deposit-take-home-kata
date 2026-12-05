package org.ikigaidigital.bdd

interface TestEnvironment {
    val baseUrl: String

    fun openConnection(): java.sql.Connection
}
