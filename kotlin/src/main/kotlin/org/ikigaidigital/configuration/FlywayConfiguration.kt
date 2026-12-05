package org.ikigaidigital.configuration

import jakarta.persistence.EntityManagerFactory
import javax.sql.DataSource
import org.flywaydb.core.Flyway
import org.springframework.beans.factory.InitializingBean
import org.springframework.boot.autoconfigure.AbstractDependsOnBeanFactoryPostProcessor
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration(proxyBeanMethods = false)
class FlywayConfiguration {

    @Bean
    fun flyway(dataSource: DataSource): Flyway =
        Flyway.configure()
            .dataSource(dataSource)
            .locations("classpath:db/migration")
            .load()

    @Bean
    fun flywayInitializer(flyway: Flyway): FlywayInitializer = FlywayInitializer(flyway)

    @Bean
    fun flywayEntityManagerFactoryDependsOnPostProcessor(): AbstractDependsOnBeanFactoryPostProcessor =
        object : AbstractDependsOnBeanFactoryPostProcessor(
            EntityManagerFactory::class.java,
            "flywayInitializer"
        ) {}

    class FlywayInitializer(private val flyway: Flyway) : InitializingBean {
        override fun afterPropertiesSet() {
            flyway.migrate()
        }
    }
}
