package org.ikigaidigital.bdd

import io.cucumber.java.Before
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import org.assertj.core.api.Assertions.assertThat
import tools.jackson.core.type.TypeReference
import tools.jackson.databind.ObjectMapper
import java.math.BigDecimal
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.sql.DriverManager
import java.time.LocalDate

class TimeDepositStepDefinitions {

    private val baseUrl = "http://localhost:8080"
    private val jdbcUrl = "jdbc:postgresql://localhost:5432/appdb"
    private val dbUser = "postgres"
    private val dbPassword = "postgres"
    private val http = HttpClient.newHttpClient()
    private val objectMapper = ObjectMapper()

    private var lastDeposits: List<Map<String, Any?>> = emptyList()

    private fun connect() = DriverManager.getConnection(jdbcUrl, dbUser, dbPassword)

    @Before
    fun resetDatabase() {
        connect().use { connection ->
            connection.createStatement().use { statement ->
                statement.executeUpdate("DELETE FROM withdrawals")
                statement.executeUpdate("DELETE FROM time_deposits")
            }
        }
    }

    @Given("a time deposit with id {int}, plan {string}, balance {double} opened on {string}")
    fun seedTimeDeposit(id: Int, plan: String, balance: Double, openedOn: String) {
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

    @Given("a withdrawal with id {int}, amount {double} on {string} for deposit {int}")
    fun seedWithdrawal(id: Int, amount: Double, date: String, depositId: Int) {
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

    @When("I retrieve all time deposits")
    fun retrieveAllTimeDeposits() {
        val request = HttpRequest.newBuilder(URI.create("$baseUrl/time-deposits")).GET().build()
        lastDeposits = sendAndParse(request)
    }

    @When("I update balances as of {string}")
    fun updateBalancesAsOf(date: String) {
        val request = HttpRequest.newBuilder(URI.create("$baseUrl/time-deposits/update-balances?date=$date"))
            .POST(HttpRequest.BodyPublishers.noBody())
            .build()
        lastDeposits = sendAndParse(request)
    }

    @When("I update balances without a date")
    fun updateBalancesWithoutDate() {
        val request = HttpRequest.newBuilder(URI.create("$baseUrl/time-deposits/update-balances"))
            .POST(HttpRequest.BodyPublishers.noBody())
            .build()
        lastDeposits = sendAndParse(request)
    }

    @Then("the response contains {int} deposits")
    fun responseContainsDeposits(count: Int) {
        assertThat(lastDeposits).hasSize(count)
    }

    @Then("deposit {int} has balance {double}")
    fun depositHasBalance(id: Int, balance: Double) {
        assertThat(deposit(id)["balance"] as Double).isEqualTo(balance)
    }

    @Then("deposit {int} has no withdrawals")
    fun depositHasNoWithdrawals(id: Int) {
        assertThat(deposit(id)["withdrawals"] as List<*>).isEmpty()
    }

    @Then("deposit {int} has {int} withdrawals")
    fun depositHasWithdrawals(id: Int, count: Int) {
        assertThat(deposit(id)["withdrawals"] as List<*>).hasSize(count)
    }

    @Then("deposit {int} has a withdrawal of amount {double} on {string}")
    fun depositHasWithdrawal(id: Int, amount: Double, date: String) {
        @Suppress("UNCHECKED_CAST")
        val withdrawals = deposit(id)["withdrawals"] as List<Map<String, Any?>>
        assertThat(withdrawals).anySatisfy { withdrawal ->
            assertThat(withdrawal["amount"] as Double).isEqualTo(amount)
            assertThat(withdrawal["date"] as String).isEqualTo(date)
        }
    }

    @Then("deposit {int} last interest applied date is {string}")
    fun depositLastInterestAppliedDateIs(id: Int, date: String) {
        assertThat(deposit(id)["lastInterestAppliedDate"] as String).isEqualTo(date)
    }

    @Then("deposit {int} last interest applied date is empty")
    fun depositLastInterestAppliedDateIsEmpty(id: Int) {
        assertThat(deposit(id)["lastInterestAppliedDate"]).isNull()
    }

    @Then("deposit {int} balance is greater than {double}")
    fun depositBalanceIsGreaterThan(id: Int, balance: Double) {
        assertThat(deposit(id)["balance"] as Double).isGreaterThan(balance)
    }

    @Then("deposit {int} last interest applied date is today")
    fun depositLastInterestAppliedDateIsToday(id: Int) {
        assertThat(deposit(id)["lastInterestAppliedDate"] as String).isEqualTo(LocalDate.now().toString())
    }

    private fun deposit(id: Int): Map<String, Any?> =
        lastDeposits.single { it["id"] as Int == id }

    private fun sendAndParse(request: HttpRequest): List<Map<String, Any?>> {
        val body = http.send(request, HttpResponse.BodyHandlers.ofString()).body()
        return objectMapper.readValue(body, object : TypeReference<List<Map<String, Any?>>>() {})
    }
}
