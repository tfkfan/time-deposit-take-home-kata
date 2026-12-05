package org.ikigaidigital.service

import org.ikigaidigital.TimeDepositCalculator
import org.ikigaidigital.api.model.TimeDeposit
import org.ikigaidigital.persistence.mapper.TimeDepositMapper
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Service
class TimeDepositService(
    private val port: TimeDepositPort
) {

    private val calculator = TimeDepositCalculator()

    @Transactional(readOnly = true)
    fun getAll(): List<TimeDeposit> =
        port.findAllOrderedById().map { TimeDepositMapper.toResponse(it) }

    @Transactional
    fun updateBalances(asOfDate: LocalDate): List<TimeDeposit> {
        val entities = port.findAllOrderedById()
        val domains = TimeDepositMapper.toDomains(entities)
        calculator.updateBalance(domains, asOfDate)

        val entitiesById = entities.associateBy { it.id }
        domains.forEach { domain ->
            val entity = entitiesById.getValue(domain.id)
            TimeDepositMapper.applyDomain(entity, domain)
        }

        val saved = port.saveAllDeposits(entities)
        return saved.map { TimeDepositMapper.toResponse(it) }
    }
}
