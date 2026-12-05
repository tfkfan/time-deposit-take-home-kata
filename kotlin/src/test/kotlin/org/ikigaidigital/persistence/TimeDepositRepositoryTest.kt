package org.ikigaidigital.persistence

import jakarta.persistence.EntityManager
import org.assertj.core.api.Assertions.assertThat
import org.ikigaidigital.persistence.entity.TimeDepositEntity
import org.ikigaidigital.persistence.entity.WithdrawalEntity
import org.ikigaidigital.persistence.repository.TimeDepositRepository
import org.ikigaidigital.support.AbstractPostgresIntegrationTest
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate

class TimeDepositRepositoryTest : AbstractPostgresIntegrationTest() {

    @Autowired
    lateinit var repository: TimeDepositRepository

    @Autowired
    lateinit var entityManager: EntityManager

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
