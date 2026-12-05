package org.ikigaidigital.bdd.inner

import org.ikigaidigital.bdd.TestEnvironment
import org.springframework.core.env.Environment
import org.springframework.stereotype.Component
import javax.sql.DataSource

@Component
class SpringTestEnvironment(
    private val environment: Environment,
    private val dataSource: DataSource
) : TestEnvironment {

    override val baseUrl: String
        get() = "http://localhost:${environment.getRequiredProperty("local.server.port")}"

    override fun openConnection(): java.sql.Connection = dataSource.connection
}
