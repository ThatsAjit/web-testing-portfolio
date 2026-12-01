package com.orangehrm.bdd.steps;

import com.orangehrm.bdd.context.ScenarioContext;
import com.orangehrm.config.ConfigReader;
import com.orangehrm.pages.EmployeeListPage;
import com.orangehrm.pages.LoginPage;
import com.orangehrm.pages.UsersPage;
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

    @Given("I open OrangeHRM")
    public void iOpenOrangeHrm() {
        ctx.setLogin(new LoginPage(ctx.driver()).open());
    }

    @When("I log in with the demo account")
    public void iLogInWithTheDemoAccount() {
        ctx.setApp(ctx.login().loginExpectingSuccess(ConfigReader.get("demo.username"), ConfigReader.get("demo.password")));
    }

    @When("I log in as {string} with password {string}")
    public void iLogInAsWithPassword(String username, String password) {
        ctx.login().login(username, password);
    }

    @Given("I am logged in with the demo account")
    public void iAmLoggedInWithTheDemoAccount() {
        iOpenOrangeHrm();
        iLogInWithTheDemoAccount();
    }

    @When("I open the {string} module")
    public void iOpenTheModule(String module) {
        ctx.app().openModule(module);
        switch (module) {
            case "PIM" -> ctx.setEmployees(new EmployeeListPage(ctx.driver()).waitForLoad());
            case "Admin" -> ctx.setUsers(new UsersPage(ctx.driver()).waitForLoad());
            default -> throw new IllegalArgumentException("No page object for module " + module);
        }
    }

    @When("I log out")
    public void iLogOut() {
        ctx.setLogin(ctx.app().logout());
    }

    @Then("the login page shows the hint {string}")
    public void theLoginPageShowsTheHint(String hint) {
        assertTrue(ctx.login().hints().contains(hint), "Hints: " + ctx.login().hints());
    }

    @Then("I see the login error {string}")
    public void iSeeTheLoginError(String error) {
        assertEquals(ctx.login().errorMessage(), error, "Login error");
    }

    @Then("I am on the login page")
    public void iAmOnTheLoginPage() {
        assertTrue(new LoginPage(ctx.driver()).waitForLoad().isDisplayed(), "Login form is shown");
        assertTrue(ctx.driver().getCurrentUrl().contains("/auth/login"), ctx.driver().getCurrentUrl());
    }

    @Then("I am on the {string} page")
    public void iAmOnThePage(String breadcrumb) {
        assertEquals(ctx.app().breadcrumb(), breadcrumb, "Breadcrumb");
    }

    @Then("the main menu includes:")
    public void theMainMenuIncludes(List<String> expected) {
        List<String> menu = ctx.app().menuItems();
        for (String item : expected) {
            assertTrue(menu.contains(item), item + " in " + menu);
        }
    }
}
