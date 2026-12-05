package org.ikigaidigital.service.calculator.impl

import org.ikigaidigital.TimeDeposit
import org.ikigaidigital.TimeDepositCalculator
import org.ikigaidigital.service.calculator.InterestCalculator
import org.springframework.stereotype.Component
import java.time.LocalDate

@Component
class LegacyInterestCalculator : InterestCalculator {
    val legacyCalculator = TimeDepositCalculator()

    override fun updateBalance(xs: List<TimeDeposit>, asOfDate: LocalDate) {
        legacyCalculator.updateBalance(xs, asOfDate)
    }
}
