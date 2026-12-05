package org.ikigaidigital.persistence.entity

import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.OneToMany
import jakarta.persistence.OrderBy
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.LocalDate

@Entity
@Table(name = "time_deposits")
open class TimeDepositEntity(
    @Id
    @Column(name = "id", nullable = false)
    var id: Int,

    @Column(name = "plan_type", nullable = false)
    var planType: String,

    @Column(name = "opened_date", nullable = false)
    var openedDate: LocalDate,

    @Column(name = "last_interest_applied_date")
    var lastInterestAppliedDate: LocalDate?,

    @Column(name = "balance", nullable = false, precision = 19, scale = 2)
    var balance: BigDecimal,

    @OneToMany(mappedBy = "timeDeposit", cascade = [CascadeType.ALL], orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("id ASC")
    var withdrawals: MutableList<WithdrawalEntity> = mutableListOf()
)
