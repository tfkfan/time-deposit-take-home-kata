package org.ikigaidigital.persistence.mapper

import org.ikigaidigital.TimeDeposit
import org.ikigaidigital.persistence.entity.TimeDepositEntity
import org.ikigaidigital.persistence.entity.WithdrawalEntity
import org.ikigaidigital.api.model.TimeDeposit as TimeDepositResponse
import org.ikigaidigital.api.model.Withdrawal as WithdrawalResponse
import java.math.BigDecimal

object TimeDepositMapper {

    fun toDomain(entity: TimeDepositEntity): TimeDeposit =
        TimeDeposit(
            id = entity.id,
            planType = entity.planType,
            balance = entity.balance.toDouble(),
            openedDate = entity.openedDate,
            lastInterestAppliedDate = entity.lastInterestAppliedDate
        )

    fun toDomains(entities: List<TimeDepositEntity>): List<TimeDeposit> = entities.map(::toDomain)

    fun applyDomain(entity: TimeDepositEntity, domain: TimeDeposit) {
        entity.balance = BigDecimal.valueOf(domain.balance)
        entity.lastInterestAppliedDate = domain.lastInterestAppliedDate
    }

    fun toResponse(entity: TimeDepositEntity): TimeDepositResponse =
        TimeDepositResponse(
            id = entity.id,
            planType = entity.planType,
            balance = entity.balance.toDouble(),
            openedDate = entity.openedDate,
            withdrawals = entity.withdrawals.map { toResponse(it) },
            lastInterestAppliedDate = entity.lastInterestAppliedDate
        )

    fun toResponse(withdrawal: WithdrawalEntity): WithdrawalResponse =
        WithdrawalResponse(
            amount = withdrawal.amount.toDouble(),
            date = withdrawal.date
        )
}
