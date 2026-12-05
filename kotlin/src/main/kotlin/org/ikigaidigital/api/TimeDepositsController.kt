package org.ikigaidigital.api

import org.ikigaidigital.api.model.TimeDeposit
import org.ikigaidigital.service.TimeDepositService
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate

@RestController
class TimeDepositsController(
    private val service: TimeDepositService
) : TimeDepositsApi {

    override fun getTimeDeposits(): List<TimeDeposit> = service.getAll()

    override fun updateBalances(date: LocalDate?): List<TimeDeposit> =
        service.updateBalances(date ?: LocalDate.now())
}
