package org.ikigaidigital.service

import org.assertj.core.api.Assertions.assertThat
import org.ikigaidigital.TimeDeposit
import org.ikigaidigital.service.calculator.impl.DroolsInterestCalculator
import org.junit.jupiter.api.Test
import java.time.LocalDate

class DroolsInterestCalculatorTest {

    private val calculator = DroolsInterestCalculator()

    @Test
    fun `interest rules resource is on the classpath`() {
        assertThat(javaClass.classLoader.getResource("rules/interest-rules.drl")).isNotNull()
    }

    @Test
    fun `supersonic plan earns seven percent once older than 60 days`() {
        val deposits = listOf(TimeDeposit(1, "supersonic", 100000.00, LocalDate.of(2024, 1, 1)))

        calculator.updateBalance(deposits, LocalDate.of(2024, 3, 15))

        assertThat(deposits[0].balance).isEqualTo(100583.33)
        assertThat(deposits[0].lastInterestAppliedDate).isEqualTo(LocalDate.of(2024, 3, 15))
    }

    @Test
    fun `supersonic plan earns nothing within 60 days`() {
        val deposits = listOf(TimeDeposit(1, "supersonic", 100000.00, LocalDate.of(2024, 1, 1)))

        calculator.updateBalance(deposits, LocalDate.of(2024, 2, 15))

        assertThat(deposits[0].balance).isEqualTo(100000.00)
        assertThat(deposits[0].lastInterestAppliedDate).isNull()
    }

    @Test
    fun `divine plan earns ten percent once older than 90 days`() {
        val deposits = listOf(TimeDeposit(1, "divine", 100000.00, LocalDate.of(2024, 1, 1)))

        calculator.updateBalance(deposits, LocalDate.of(2024, 4, 15))

        assertThat(deposits[0].balance).isEqualTo(100833.33)
        assertThat(deposits[0].lastInterestAppliedDate).isEqualTo(LocalDate.of(2024, 4, 15))
    }

    @Test
    fun `divine plan earns nothing within 90 days`() {
        val deposits = listOf(TimeDeposit(1, "divine", 100000.00, LocalDate.of(2024, 1, 1)))

        calculator.updateBalance(deposits, LocalDate.of(2024, 3, 15))

        assertThat(deposits[0].balance).isEqualTo(100000.00)
        assertThat(deposits[0].lastInterestAppliedDate).isNull()
    }

    @Test
    fun `legacy plan type earns nothing through drools`() {
        val deposits = listOf(TimeDeposit(1, "basic", 1234567.00, LocalDate.of(2024, 1, 15)))

        calculator.updateBalance(deposits, LocalDate.of(2024, 2, 4))

        assertThat(deposits[0].balance).isEqualTo(1234567.00)
        assertThat(deposits[0].lastInterestAppliedDate).isNull()
    }
}
