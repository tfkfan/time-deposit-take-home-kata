package org.ikigaidigital.service

import org.ikigaidigital.persistence.entity.TimeDepositEntity

interface TimeDepositPort {
    fun findAllOrderedById(): List<TimeDepositEntity>
    fun saveAllDeposits(entities: List<TimeDepositEntity>): List<TimeDepositEntity>
}
