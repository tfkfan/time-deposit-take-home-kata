package org.ikigaidigital.persistence.repository

import org.ikigaidigital.persistence.entity.TimeDepositEntity

interface TimeDepositPort {
    fun findAllOrderedById(): List<TimeDepositEntity>
    fun findAllOrderedByIdForUpdate(): List<TimeDepositEntity>
    fun saveAllDeposits(entities: List<TimeDepositEntity>): List<TimeDepositEntity>
}
