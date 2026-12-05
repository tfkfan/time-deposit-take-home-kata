package org.ikigaidigital.bdd.inner

import io.cucumber.java.Before
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import org.ikigaidigital.bdd.TestEnvironment
import org.ikigaidigital.bdd.TimeDepositStepDefinitions

class InnerTimeDepositStepDefinitions(
    environment: TestEnvironment
) : TimeDepositStepDefinitions(environment) {

    @Before
    override fun resetDatabase() {
        super.resetDatabase()
    }

    @Given("a time deposit with id {int}, plan {string}, balance {double} opened on {string}")
    override fun seedTimeDeposit(id: Int, plan: String, balance: Double, openedOn: String) {
        super.seedTimeDeposit(id, plan, balance, openedOn)
    }

    @Given("a withdrawal with id {int}, amount {double} on {string} for deposit {int}")
    override fun seedWithdrawal(id: Int, amount: Double, date: String, depositId: Int) {
        super.seedWithdrawal(id, amount, date, depositId)
    }

    @When("I retrieve all time deposits")
    override fun retrieveAllTimeDeposits() {
        super.retrieveAllTimeDeposits()
    }

    @When("I update balances as of {string}")
    override fun updateBalancesAsOf(date: String) {
        super.updateBalancesAsOf(date)
    }

    @When("I update balances without a date")
    override fun updateBalancesWithoutDate() {
        super.updateBalancesWithoutDate()
    }

    @Then("the response contains {int} deposits")
    override fun responseContainsDeposits(count: Int) {
        super.responseContainsDeposits(count)
    }

    @Then("deposit {int} has balance {double}")
    override fun depositHasBalance(id: Int, balance: Double) {
        super.depositHasBalance(id, balance)
    }

    @Then("deposit {int} has no withdrawals")
    override fun depositHasNoWithdrawals(id: Int) {
        super.depositHasNoWithdrawals(id)
    }

    @Then("deposit {int} has {int} withdrawals")
    override fun depositHasWithdrawals(id: Int, count: Int) {
        super.depositHasWithdrawals(id, count)
    }

    @Then("deposit {int} has a withdrawal of amount {double} on {string}")
    override fun depositHasWithdrawal(id: Int, amount: Double, date: String) {
        super.depositHasWithdrawal(id, amount, date)
    }

    @Then("deposit {int} last interest applied date is {string}")
    override fun depositLastInterestAppliedDateIs(id: Int, date: String) {
        super.depositLastInterestAppliedDateIs(id, date)
    }

    @Then("deposit {int} last interest applied date is empty")
    override fun depositLastInterestAppliedDateIsEmpty(id: Int) {
        super.depositLastInterestAppliedDateIsEmpty(id)
    }

    @Then("deposit {int} balance is greater than {double}")
    override fun depositBalanceIsGreaterThan(id: Int, balance: Double) {
        super.depositBalanceIsGreaterThan(id, balance)
    }

    @Then("deposit {int} last interest applied date is today")
    override fun depositLastInterestAppliedDateIsToday(id: Int) {
        super.depositLastInterestAppliedDateIsToday(id)
    }
}
