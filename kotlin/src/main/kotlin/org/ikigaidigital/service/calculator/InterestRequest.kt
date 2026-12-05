package org.ikigaidigital.service.calculator

class InterestRequest(
    val planType: String,
    val balance: Double,
    val ageInDays: Int,
) {
    var interest: Double = 0.0
}
