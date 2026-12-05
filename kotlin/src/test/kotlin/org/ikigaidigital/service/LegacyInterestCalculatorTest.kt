package org.ikigaidigital.service

import org.assertj.core.api.Assertions.assertThat
import org.ikigaidigital.TimeDeposit
import org.ikigaidigital.service.calculator.impl.LegacyInterestCalculator
import org.junit.jupiter.api.Test
import java.time.LocalDate

class LegacyInterestCalculatorTest {

    private val calculator = LegacyInterestCalculator()

    @Test
    fun `applies the documented literal balances and dates`() {
        val deposits = listOf(
            TimeDeposit(1, "basic", 1234567.00, LocalDate.of(2024, 1, 1)),
            TimeDeposit(2, "student", 50000.00, LocalDate.of(2024, 1, 1)),
            TimeDeposit(3, "premium", 250000.00, LocalDate.of(2024, 1, 1)),
            TimeDeposit(4, "gold", 100000.00, LocalDate.of(2024, 1, 1))
        )

        calculator.updateBalance(deposits, LocalDate.of(2024, 2, 15))

        assertThat(deposits[0].balance).isEqualTo(1235595.81)
        assertThat(deposits[0].lastInterestAppliedDate).isEqualTo(LocalDate.of(2024, 2, 15))
        assertThat(deposits[1].balance).isEqualTo(50125.00)
        assertThat(deposits[1].lastInterestAppliedDate).isEqualTo(LocalDate.of(2024, 2, 15))
        assertThat(deposits[2].balance).isEqualTo(250000.00)
        assertThat(deposits[2].lastInterestAppliedDate).isNull()
        assertThat(deposits[3].balance).isEqualTo(100000.00)
        assertThat(deposits[3].lastInterestAppliedDate).isNull()
    }
}
