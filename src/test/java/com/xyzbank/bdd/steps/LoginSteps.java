package com.xyzbank.bdd.steps;

import com.xyzbank.bdd.context.ScenarioContext;
import com.xyzbank.pages.LoginPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class LoginSteps {

    private final ScenarioContext ctx;

    public LoginSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @Given("I open the bank")
    public void iOpenTheBank() {
        ctx.setLogin(new LoginPage(ctx.driver()).open());
    }

    @When("I choose Customer Login")
    public void iChooseCustomerLogin() {
        ctx.setCustomerLogin(ctx.login().customerLogin());
    }

    @Given("I am logged in as customer {string}")
    public void iAmLoggedInAsCustomer(String fullName) {
        iOpenTheBank();
        iChooseCustomerLogin();
        iLogInAsCustomer(fullName);
    }

    @When("I log in as customer {string}")
    public void iLogInAsCustomer(String fullName) {
        if (!ctx.driver().getCurrentUrl().endsWith("#/customer")) {
            iChooseCustomerLogin();
        }
        ctx.setAccount(ctx.customerLogin().loginAs(fullName));
    }

    @Given("I am logged in as the bank manager")
    public void iAmLoggedInAsTheBankManager() {
        iOpenTheBank();
        ctx.setManager(ctx.login().managerLogin());
    }

    @When("I go to the home page")
    public void iGoToTheHomePage() {
        ctx.setLogin(ctx.manager().home());
    }

    @When("I log out")
    public void iLogOut() {
        ctx.setCustomerLogin(ctx.account().logout());
    }

    @Then("the customer dropdown lists:")
    public void theCustomerDropdownLists(List<String> expected) {
        assertEquals(ctx.customerLogin().customerNames(), expected, "Customer names");
    }

    @Then("I am on the customer login page")
    public void iAmOnTheCustomerLoginPage() {
        assertTrue(ctx.customerLogin().isDisplayed(), "Customer dropdown is shown");
        assertTrue(ctx.driver().getCurrentUrl().endsWith("#/customer"), ctx.driver().getCurrentUrl());
    }

    @Then("I am on the account page")
    public void iAmOnTheAccountPage() {
        assertTrue(ctx.driver().getCurrentUrl().endsWith("#/account"), ctx.driver().getCurrentUrl());
    }
}
