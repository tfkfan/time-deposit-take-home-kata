package org.ikigaidigital.persistence.repository

import org.ikigaidigital.persistence.entity.TimeDepositEntity
import org.ikigaidigital.service.TimeDepositPort
import org.springframework.data.jpa.repository.JpaRepository

interface TimeDepositRepository : JpaRepository<TimeDepositEntity, Int>, TimeDepositPort {
    fun findAllByOrderByIdAsc(): List<TimeDepositEntity>

    override fun findAllOrderedById(): List<TimeDepositEntity> = findAllByOrderByIdAsc()

    override fun saveAllDeposits(entities: List<TimeDepositEntity>): List<TimeDepositEntity> = saveAll(entities)
}
