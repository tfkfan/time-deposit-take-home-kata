package org.ikigaidigital

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import java.time.LocalDate
import java.util.stream.Stream

class TimeDepositCalculatorTest {

    private val calculator = TimeDepositCalculator()

    companion object {
        @JvmStatic
        fun interestCases(): Stream<Arguments> = Stream.of(
            Arguments.of("basic", 1234567.00, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 2, 15), 1235595.81, LocalDate.of(2024, 2, 15)),
            Arguments.of("student", 50000.00, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 2, 15), 50125.00, LocalDate.of(2024, 2, 15)),
            Arguments.of("basic", 1000.00, LocalDate.of(2024, 1, 15), LocalDate.of(2024, 2, 14), 1000.00, null),
            Arguments.of("premium", 250000.00, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 2, 15), 250000.00, null),
            Arguments.of("premium", 250000.00, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 2, 16), 251041.67, LocalDate.of(2024, 2, 16)),
            Arguments.of("gold", 100000.00, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 6, 1), 100000.00, null)
        )
    }

    @ParameterizedTest
    @MethodSource("interestCases")
    fun `updateBalance applies the plan rule and records the applied date`(
        planType: String,
        initialBalance: Double,
        openedDate: LocalDate,
        asOfDate: LocalDate,
        expectedBalance: Double,
        expectedLastInterestAppliedDate: LocalDate?
    ) {
        val deposit = TimeDeposit(1, planType, initialBalance, openedDate)

        calculator.updateBalance(listOf(deposit), asOfDate)

        assertThat(deposit.balance).isEqualTo(expectedBalance)
        assertThat(deposit.lastInterestAppliedDate).isEqualTo(expectedLastInterestAppliedDate)
    }
}
