package com.xyzbank.bdd.steps;

import com.xyzbank.bdd.context.ScenarioContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class ManagerSteps {

    private final ScenarioContext ctx;

    public ManagerSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @When("I add a customer {string} {string} with post code {string}")
    public void iAddACustomer(String firstName, String lastName, String postCode) {
        ctx.setLastAlert(ctx.manager().addCustomer(firstName, lastName, postCode));
    }

    @When("I open a {string} account for {string}")
    public void iOpenAnAccountFor(String currency, String customerFullName) {
        ctx.setLastAlert(ctx.manager().openAccount(customerFullName, currency));
    }

    @When("I open the customers list")
    public void iOpenTheCustomersList() {
        ctx.setCustomers(ctx.manager().openCustomers());
    }

    @When("I search customers for {string}")
    public void iSearchCustomersFor(String text) {
        ctx.customers().search(text);
    }

    @When("I delete the customer {string}")
    public void iDeleteTheCustomer(String firstName) {
        ctx.customers().deleteCustomer(firstName);
    }

    @Then("I see the alert {string}")
    public void iSeeTheAlert(String expected) {
        assertEquals(ctx.lastAlert(), expected, "Alert text");
    }

    @Then("the customers list has {int} rows")
    public void theCustomersListHasRows(int count) {
        assertEquals(ctx.customers().rowCount(), count, "Customer rows");
    }

    @Then("the customers list includes:")
    public void theCustomersListIncludes(List<List<String>> expectedRows) {
        List<List<String>> rows = ctx.customers().rows();
        for (List<String> expected : expectedRows) {
            assertTrue(rows.contains(expected), "Expected row " + expected + " in " + rows);
        }
    }

    @Then("the customers list shows only {string}")
    public void theCustomersListShowsOnly(String fullName) {
        assertEquals(ctx.customers().fullNames(), List.of(fullName), "Customer names");
    }

    @Then("the customers list does not include {string}")
    public void theCustomersListDoesNotInclude(String fullName) {
        assertFalse(ctx.customers().fullNames().contains(fullName), ctx.customers().fullNames().toString());
    }
}
