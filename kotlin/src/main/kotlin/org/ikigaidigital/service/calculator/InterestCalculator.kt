package org.ikigaidigital.service.calculator

import org.ikigaidigital.TimeDeposit
import java.time.LocalDate

interface InterestCalculator {
    fun updateBalance(xs: List<TimeDeposit>, asOfDate: LocalDate)
}