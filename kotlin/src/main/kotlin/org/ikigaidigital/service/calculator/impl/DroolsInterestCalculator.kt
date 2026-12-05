package org.ikigaidigital.service.calculator.impl

import org.ikigaidigital.TimeDeposit
import org.ikigaidigital.service.calculator.InterestCalculator
import org.ikigaidigital.service.calculator.InterestRequest
import org.kie.api.KieServices
import org.kie.api.builder.Message
import org.kie.api.runtime.KieContainer
import org.springframework.stereotype.Component
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Component
class DroolsInterestCalculator : InterestCalculator {

    private val kieContainer: KieContainer = buildKieContainer()

    private fun buildKieContainer(): KieContainer {
        val kieServices = KieServices.Factory.get()
        val releaseId = kieServices.newReleaseId("org.ikigaidigital", "interest-rules", "1.0.0")
        val kieFileSystem = kieServices.newKieFileSystem()
        kieFileSystem.generateAndWritePomXML(releaseId)
        kieFileSystem.write(kieServices.resources.newClassPathResource("rules/interest-rules.drl"))
        val kieBuilder = kieServices.newKieBuilder(kieFileSystem).buildAll()
        val results = kieBuilder.results
        if (results.hasMessages(Message.Level.ERROR)) {
            val messages = results.getMessages(Message.Level.ERROR).joinToString("; ") { it.text }
            throw IllegalStateException("Failed to build Drools rules: $messages")
        }
        return kieServices.newKieContainer(releaseId)
    }

    override fun updateBalance(xs: List<TimeDeposit>, asOfDate: LocalDate) {
        val session = kieContainer.newKieSession()
        try {
            val requests = xs.map { deposit ->
                InterestRequest(
                    planType = deposit.planType,
                    balance = deposit.balance,
                    ageInDays = ChronoUnit.DAYS.between(deposit.openedDate, asOfDate).toInt(),
                )
            }
            requests.forEach { session.insert(it) }
            session.fireAllRules()
            xs.zip(requests).forEach { (deposit, request) ->
                apply(deposit, request.interest, asOfDate)
            }
        } finally {
            session.dispose()
        }
    }

    private fun apply(deposit: TimeDeposit, interest: Double, asOfDate: LocalDate) {
        val rounded = BigDecimal(interest).setScale(2, RoundingMode.HALF_UP)
        deposit.balance += rounded.toDouble()
        if (interest > 0) deposit.lastInterestAppliedDate = asOfDate
    }
}
