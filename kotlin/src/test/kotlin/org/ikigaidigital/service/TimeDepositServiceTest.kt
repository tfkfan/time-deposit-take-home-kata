package org.ikigaidigital.service

import org.assertj.core.api.Assertions.assertThat
import org.ikigaidigital.persistence.entity.TimeDepositEntity
import org.ikigaidigital.persistence.entity.WithdrawalEntity
import org.ikigaidigital.persistence.repository.TimeDepositPort
import org.ikigaidigital.service.calculator.impl.DroolsInterestCalculator
import org.ikigaidigital.service.calculator.impl.LegacyInterestCalculator
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.LocalDate

class TimeDepositServiceTest {

    private class FakePort(private val entities: List<TimeDepositEntity>) : TimeDepositPort {
        var saved: List<TimeDepositEntity>? = null

        override fun findAllOrderedById(): List<TimeDepositEntity> = entities

        override fun findAllOrderedByIdForUpdate(): List<TimeDepositEntity> = entities

        override fun saveAllDeposits(entities: List<TimeDepositEntity>): List<TimeDepositEntity> {
            saved = entities
            return entities
        }
    }

    private fun deposit(id: Int, planType: String, balance: String, openedDate: LocalDate) =
        TimeDepositEntity(
            id = id,
            planType = planType,
            openedDate = openedDate,
            lastInterestAppliedDate = null,
            balance = BigDecimal(balance)
        )

    @Test
    fun `updateBalances recalculates and persists literal balances`() {
        val port = FakePort(
            listOf(
                deposit(1, "basic", "1234567.00", LocalDate.of(2024, 1, 1)),
                deposit(2, "student", "50000.00", LocalDate.of(2024, 1, 1)),
                deposit(3, "premium", "250000.00", LocalDate.of(2024, 1, 1)),
                deposit(4, "gold", "100000.00", LocalDate.of(2024, 1, 1))
            )
        )
        val service = TimeDepositService(port, DroolsInterestCalculator(), LegacyInterestCalculator())

        val result = service.updateBalances(LocalDate.of(2024, 2, 15))

        val saved = port.saved!!
        assertThat(saved[0].balance).isEqualByComparingTo("1235595.81")
        assertThat(saved[0].lastInterestAppliedDate).isEqualTo(LocalDate.of(2024, 2, 15))
        assertThat(saved[1].balance).isEqualByComparingTo("50125.00")
        assertThat(saved[1].lastInterestAppliedDate).isEqualTo(LocalDate.of(2024, 2, 15))
        assertThat(saved[2].balance).isEqualByComparingTo("250000.00")
        assertThat(saved[2].lastInterestAppliedDate).isNull()
        assertThat(saved[3].balance).isEqualByComparingTo("100000.00")
        assertThat(saved[3].lastInterestAppliedDate).isNull()

        assertThat(result.map { it.balance }).containsExactly(1235595.81, 50125.00, 250000.00, 100000.00)
        assertThat(result.map { it.id }).containsExactly(1, 2, 3, 4)
    }

    @Test
    fun `updateBalances routes new plan types through the drools engine`() {
        val port = FakePort(
            listOf(
                deposit(1, "supersonic", "100000.00", LocalDate.of(2024, 1, 1)),
                deposit(2, "divine", "100000.00", LocalDate.of(2024, 1, 1))
            )
        )
        val service = TimeDepositService(port, DroolsInterestCalculator(), LegacyInterestCalculator())

        val result = service.updateBalances(LocalDate.of(2024, 4, 15))

        val saved = port.saved!!
        assertThat(saved[0].balance).isEqualByComparingTo("100583.33")
        assertThat(saved[0].lastInterestAppliedDate).isEqualTo(LocalDate.of(2024, 4, 15))
        assertThat(saved[1].balance).isEqualByComparingTo("100833.33")
        assertThat(saved[1].lastInterestAppliedDate).isEqualTo(LocalDate.of(2024, 4, 15))

        assertThat(result.map { it.balance }).containsExactly(100583.33, 100833.33)
        assertThat(result.map { it.id }).containsExactly(1, 2)
    }

    @Test
    fun `updateBalances skips deposits already updated as of the date`() {
        val alreadyUpdated = deposit(1, "basic", "1234567.00", LocalDate.of(2024, 1, 1))
        alreadyUpdated.lastInterestAppliedDate = LocalDate.of(2024, 2, 15)
        val port = FakePort(listOf(alreadyUpdated))
        val service = TimeDepositService(port, DroolsInterestCalculator(), LegacyInterestCalculator())

        val result = service.updateBalances(LocalDate.of(2024, 2, 15))

        assertThat(port.saved).isEmpty()
        assertThat(result).hasSize(1)
        assertThat(result[0].balance).isEqualTo(1234567.00)
        assertThat(result[0].lastInterestAppliedDate).isEqualTo(LocalDate.of(2024, 2, 15))
    }

    @Test
    fun `getAll maps deposits and their withdrawals to responses`() {
        val deposit = deposit(2, "student", "50000.00", LocalDate.of(2024, 1, 1))
        deposit.withdrawals.add(
            WithdrawalEntity(
                id = 1,
                amount = BigDecimal("250.00"),
                date = LocalDate.of(2024, 6, 30),
                timeDeposit = deposit
            )
        )
        val service =
            TimeDepositService(FakePort(listOf(deposit)), DroolsInterestCalculator(), LegacyInterestCalculator())

        val result = service.getAll()

        assertThat(result).hasSize(1)
        assertThat(result[0].id).isEqualTo(2)
        assertThat(result[0].planType).isEqualTo("student")
        assertThat(result[0].balance).isEqualTo(50000.00)
        assertThat(result[0].openedDate).isEqualTo(LocalDate.of(2024, 1, 1))
        assertThat(result[0].lastInterestAppliedDate).isNull()
        assertThat(result[0].withdrawals).hasSize(1)
        assertThat(result[0].withdrawals[0].amount).isEqualTo(250.00)
        assertThat(result[0].withdrawals[0].date).isEqualTo(LocalDate.of(2024, 6, 30))
    }
}
