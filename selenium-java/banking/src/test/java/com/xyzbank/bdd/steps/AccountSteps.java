package com.xyzbank.bdd.steps;

import com.xyzbank.bdd.context.ScenarioContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.Arrays;
import java.util.List;

import static org.testng.Assert.assertEquals;

public class AccountSteps {

    private final ScenarioContext ctx;

    public AccountSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @When("I deposit {int}")
    public void iDeposit(int amount) {
        ctx.setLastMessage(ctx.account().deposit(amount));
    }

    @When("I withdraw {int}")
    public void iWithdraw(int amount) {
        ctx.setLastMessage(ctx.account().withdraw(amount));
    }

    @When("I switch to account {string}")
    public void iSwitchToAccount(String accountNumber) {
        ctx.account().selectAccount(accountNumber);
    }

    @When("I open the transactions list")
    public void iOpenTheTransactionsList() {
        ctx.setTransactions(ctx.account().openTransactions());
    }

    @When("I reset the transactions")
    public void iResetTheTransactions() {
        ctx.transactions().reset();
    }

    @Then("I see the welcome name {string}")
    public void iSeeTheWelcomeName(String name) {
        assertEquals(ctx.account().welcomeName(), name, "Welcome name");
    }

    @Then("the account number is {string}")
    public void theAccountNumberIs(String accountNumber) {
        assertEquals(ctx.account().accountNumber(), accountNumber, "Account number");
    }

    @Then("the balance is {int}")
    public void theBalanceIs(int balance) {
        assertEquals(ctx.account().balance(), balance, "Balance");
    }

    @Then("the currency is {string}")
    public void theCurrencyIs(String currency) {
        assertEquals(ctx.account().currency(), currency, "Currency");
    }

    @Then("my accounts are {string}")
    public void myAccountsAre(String commaSeparated) {
        List<String> expected = Arrays.stream(commaSeparated.split(",")).map(String::trim).toList();
        assertEquals(ctx.account().accountNumbers(), expected, "Account numbers");
    }

    @Then("I see the message {string}")
    public void iSeeTheMessage(String message) {
        assertEquals(ctx.lastMessage(), message, "Status message");
    }

    @Then("the transactions list has {int} rows")
    public void theTransactionsListHasRows(int count) {
        ctx.transactions().waitForRows(count);
        assertEquals(ctx.transactions().rowCount(), count, "Transaction rows");
    }

    @Then("the transactions list is empty")
    public void theTransactionsListIsEmpty() {
        assertEquals(ctx.transactions().rowCount(), 0, "Transaction rows");
    }

    @Then("transaction {int} is a {string} of {int}")
    public void transactionIsAOf(int index, String type, int amount) {
        List<String> row = ctx.transactions().rows().get(index - 1);
        assertEquals(row.subList(1, 3), List.of(String.valueOf(amount), type), "Transaction " + index);
    }
}
