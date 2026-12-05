package org.ikigaidigital.persistence

import jakarta.persistence.EntityManager
import org.assertj.core.api.Assertions.assertThat
import org.ikigaidigital.persistence.entity.TimeDepositEntity
import org.ikigaidigital.persistence.entity.WithdrawalEntity
import org.ikigaidigital.persistence.repository.TimeDepositRepository
import org.ikigaidigital.support.AbstractPostgresIntegrationTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.postgresql.util.PSQLException
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.core.NestedExceptionUtils
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate
import javax.sql.DataSource

class TimeDepositRepositoryTest : AbstractPostgresIntegrationTest() {

    @Autowired
    lateinit var repository: TimeDepositRepository

    @Autowired
    lateinit var entityManager: EntityManager

    @Autowired
    lateinit var jdbcTemplate: JdbcTemplate

    @Autowired
    lateinit var dataSource: DataSource

    @Test
    fun `inserting a duplicate primary key surfaces a PSQLException 23505 cause`() {
        val ex = assertThrows<DataIntegrityViolationException> {
            jdbcTemplate.update(
                """
                INSERT INTO time_deposits (id, plan_type, opened_date, last_interest_applied_date, balance)
                VALUES (1, 'basic', '2024-01-01', NULL, 1.00)
                """.trimIndent()
            )
        }

        val cause = NestedExceptionUtils.getMostSpecificCause(ex)
        assertThat(cause).isInstanceOf(PSQLException::class.java)
        assertThat((cause as PSQLException).sqlState).isEqualTo("23505")
    }

    @Test
    @Transactional
    fun `findAllOrderedByIdForUpdate skips rows locked by another connection`() {
        val locked = dataSource.connection
        try {
            locked.autoCommit = false
            locked.createStatement().use { statement ->
                statement.executeQuery("SELECT id FROM time_deposits WHERE id = 1 FOR UPDATE").use { rows ->
                    assertThat(rows.next()).isTrue()
                }
            }

            val ids = repository.findAllOrderedByIdForUpdate().map { it.id }
            assertThat(ids).containsExactly(2, 3, 4)
        } finally {
            locked.rollback()
            locked.close()
        }
    }

    @Test
    @Transactional
    fun `persists and reloads a deposit with its withdrawals`() {
        val deposit = TimeDepositEntity(
            id = 100,
            planType = "basic",
            openedDate = LocalDate.of(2024, 1, 1),
            lastInterestAppliedDate = null,
            balance = BigDecimal("1234567.00")
        )
        deposit.withdrawals.addAll(
            listOf(
                WithdrawalEntity(
                    id = 1001,
                    amount = BigDecimal("250.00"),
                    date = LocalDate.of(2024, 6, 30),
                    timeDeposit = deposit
                ),
                WithdrawalEntity(
                    id = 1002,
                    amount = BigDecimal("500.00"),
                    date = LocalDate.of(2024, 8, 15),
                    timeDeposit = deposit
                )
            )
        )

        repository.saveAndFlush(deposit)
        entityManager.clear()

        val reloaded = repository.findById(100).get()
        assertThat(reloaded.planType).isEqualTo("basic")
        assertThat(reloaded.openedDate).isEqualTo(LocalDate.of(2024, 1, 1))
        assertThat(reloaded.lastInterestAppliedDate).isNull()
        assertThat(reloaded.balance).isEqualByComparingTo("1234567.00")
        assertThat(reloaded.withdrawals).hasSize(2)
        assertThat(reloaded.withdrawals[0].amount).isEqualByComparingTo("250.00")
        assertThat(reloaded.withdrawals[0].date).isEqualTo(LocalDate.of(2024, 6, 30))
        assertThat(reloaded.withdrawals[1].amount).isEqualByComparingTo("500.00")
        assertThat(reloaded.withdrawals[1].date).isEqualTo(LocalDate.of(2024, 8, 15))
    }
}
