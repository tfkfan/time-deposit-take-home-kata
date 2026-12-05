package org.ikigaidigital.persistence.repository

import jakarta.persistence.LockModeType
import jakarta.persistence.QueryHint
import org.hibernate.cfg.AvailableSettings
import org.ikigaidigital.persistence.entity.TimeDepositEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query
import org.springframework.data.jpa.repository.QueryHints

interface TimeDepositRepository : JpaRepository<TimeDepositEntity, Int>, TimeDepositPort {
    fun findAllByOrderByIdAsc(): List<TimeDepositEntity>

    override fun findAllOrderedById(): List<TimeDepositEntity> = findAllByOrderByIdAsc()

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(
        QueryHint(name = AvailableSettings.JAKARTA_LOCK_TIMEOUT, value = "-2")
    )
    @Query("SELECT t FROM TimeDepositEntity t ORDER BY t.id ASC")
    override fun findAllOrderedByIdForUpdate(): List<TimeDepositEntity>

    override fun saveAllDeposits(entities: List<TimeDepositEntity>): List<TimeDepositEntity> = saveAll(entities)
}
