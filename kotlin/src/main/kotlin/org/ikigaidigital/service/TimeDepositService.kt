package org.ikigaidigital.service

import org.ikigaidigital.api.model.TimeDeposit
import org.ikigaidigital.persistence.mapper.TimeDepositMapper
import org.ikigaidigital.persistence.repository.TimeDepositPort
import org.ikigaidigital.service.calculator.impl.DroolsInterestCalculator
import org.ikigaidigital.service.calculator.impl.LegacyInterestCalculator
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Service
class TimeDepositService(
    private val port: TimeDepositPort,
    private val droolsInterestCalculator: DroolsInterestCalculator,
    private val legacyInterestCalculator: LegacyInterestCalculator,
) {

    @Transactional(readOnly = true)
    fun getAll(): List<TimeDeposit> =
        port.findAllOrderedById().map { TimeDepositMapper.toResponse(it) }

    @Transactional
    fun updateBalances(asOfDate: LocalDate): List<TimeDeposit> {
        val entities = port.findAllOrderedById()
        val domainObjects = TimeDepositMapper.toDomains(entities)


        val (legacyDomainObjects, newDomainObjects) = domainObjects.partition {
            val age = ChronoUnit.DAYS.between(it.openedDate, asOfDate)
            age > 30 && ((it.planType == "student" && age < 366) || (it.planType == "premium" && age > 45 || it.planType == "basic"))
        }

        legacyInterestCalculator.updateBalance(legacyDomainObjects, asOfDate)
        droolsInterestCalculator.updateBalance(newDomainObjects, asOfDate)

        val entitiesById = entities.associateBy { it.id }
        domainObjects.forEach { domain ->
            val entity = entitiesById.getValue(domain.id)
            TimeDepositMapper.applyDomain(entity, domain)
        }

        val saved = port.saveAllDeposits(entities)
        return saved.map { TimeDepositMapper.toResponse(it) }
    }
}
