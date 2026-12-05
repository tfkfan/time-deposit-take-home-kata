package org.ikigaidigital.bdd

import org.assertj.core.api.Assertions.assertThat
import tools.jackson.core.type.TypeReference
import tools.jackson.databind.ObjectMapper
import java.math.BigDecimal
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.LocalDate

open class TimeDepositStepDefinitions(
    private val environment: TestEnvironment
) {

    private val http = HttpClient.newHttpClient()
    private val objectMapper = ObjectMapper()

    private var lastDeposits: List<Map<String, Any?>> = emptyList()

    private fun connect() = environment.openConnection()

    open fun resetDatabase() {
        connect().use { connection ->
            connection.createStatement().use { statement ->
                statement.executeUpdate("DELETE FROM withdrawals")
                statement.executeUpdate("DELETE FROM time_deposits")
            }
        }
    }

    open fun seedTimeDeposit(id: Int, plan: String, balance: Double, openedOn: String) {
        connect().use { connection ->
            connection.prepareStatement(
                "INSERT INTO time_deposits (id, plan_type, opened_date, last_interest_applied_date, balance) VALUES (?, ?, ?, NULL, ?)"
            ).use { statement ->
                statement.setInt(1, id)
                statement.setString(2, plan)
                statement.setObject(3, LocalDate.parse(openedOn))
                statement.setBigDecimal(4, BigDecimal.valueOf(balance))
                statement.executeUpdate()
            }
        }
    }

    open fun seedWithdrawal(id: Int, amount: Double, date: String, depositId: Int) {
        connect().use { connection ->
            connection.prepareStatement(
                "INSERT INTO withdrawals (id, time_deposit_id, amount, date) VALUES (?, ?, ?, ?)"
            ).use { statement ->
                statement.setInt(1, id)
                statement.setInt(2, depositId)
                statement.setBigDecimal(3, BigDecimal.valueOf(amount))
                statement.setObject(4, LocalDate.parse(date))
                statement.executeUpdate()
            }
        }
    }

    open fun retrieveAllTimeDeposits() {
        val request = HttpRequest.newBuilder(URI.create("${environment.baseUrl}/time-deposits")).GET().build()
        lastDeposits = sendAndParse(request)
    }

    open fun updateBalancesAsOf(date: String) {
        val request = HttpRequest.newBuilder(URI.create("${environment.baseUrl}/time-deposits/update-balances?date=$date"))
            .POST(HttpRequest.BodyPublishers.noBody())
            .build()
        lastDeposits = sendAndParse(request)
    }

    open fun updateBalancesWithoutDate() {
        val request = HttpRequest.newBuilder(URI.create("${environment.baseUrl}/time-deposits/update-balances"))
            .POST(HttpRequest.BodyPublishers.noBody())
            .build()
        lastDeposits = sendAndParse(request)
    }

    open fun responseContainsDeposits(count: Int) {
        assertThat(lastDeposits).hasSize(count)
    }

    open fun depositHasBalance(id: Int, balance: Double) {
        assertThat(deposit(id)["balance"] as Double).isEqualTo(balance)
    }

    open fun depositHasNoWithdrawals(id: Int) {
        assertThat(deposit(id)["withdrawals"] as List<*>).isEmpty()
    }

    open fun depositHasWithdrawals(id: Int, count: Int) {
        assertThat(deposit(id)["withdrawals"] as List<*>).hasSize(count)
    }

    open fun depositHasWithdrawal(id: Int, amount: Double, date: String) {
        @Suppress("UNCHECKED_CAST")
        val withdrawals = deposit(id)["withdrawals"] as List<Map<String, Any?>>
        assertThat(withdrawals).anySatisfy { withdrawal ->
            assertThat(withdrawal["amount"] as Double).isEqualTo(amount)
            assertThat(withdrawal["date"] as String).isEqualTo(date)
        }
    }

    open fun depositLastInterestAppliedDateIs(id: Int, date: String) {
        assertThat(deposit(id)["lastInterestAppliedDate"] as String).isEqualTo(date)
    }

    open fun depositLastInterestAppliedDateIsEmpty(id: Int) {
        assertThat(deposit(id)["lastInterestAppliedDate"]).isNull()
    }

    open fun depositBalanceIsGreaterThan(id: Int, balance: Double) {
        assertThat(deposit(id)["balance"] as Double).isGreaterThan(balance)
    }

    open fun depositLastInterestAppliedDateIsToday(id: Int) {
        assertThat(deposit(id)["lastInterestAppliedDate"] as String).isEqualTo(LocalDate.now().toString())
    }

    private fun deposit(id: Int): Map<String, Any?> =
        lastDeposits.single { it["id"] as Int == id }

    private fun sendAndParse(request: HttpRequest): List<Map<String, Any?>> {
        val body = http.send(request, HttpResponse.BodyHandlers.ofString()).body()
        return objectMapper.readValue(body, object : TypeReference<List<Map<String, Any?>>>() {})
    }
}
