package com.cura.bdd.steps;

import com.cura.bdd.context.ScenarioContext;
import com.cura.config.ConfigReader;
import com.cura.pages.AppointmentPage;
import com.cura.pages.HistoryPage;
import com.cura.pages.HomePage;
import com.cura.pages.LoginPage;
import com.cura.pages.SideMenu;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class LoginSteps {

    private final ScenarioContext ctx;

    public LoginSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @Given("I open CURA Healthcare")
    public void iOpenCuraHealthcare() {
        ctx.setHome(new HomePage(ctx.driver()).open());
    }

    /** Logged out: lands on the login page. Logged in: opens the appointment form straight away. */
    @When("I click Make Appointment")
    public void iClickMakeAppointment() {
        ctx.home().clickMakeAppointment();
        LoginPage login = new LoginPage(ctx.driver());
        AppointmentPage appointment = new AppointmentPage(ctx.driver());
        new WebDriverWait(ctx.driver(), Duration.ofSeconds(ConfigReader.getInt("explicit.wait.seconds")))
                .until(d -> login.isDisplayed() || appointment.isDisplayed());
        if (login.isDisplayed()) {
            ctx.setLogin(login);
        } else {
            ctx.setAppointment(appointment);
        }
    }

    @When("I log in with the demo account")
    public void iLogInWithTheDemoAccount() {
        ctx.setAppointment(ctx.login().loginExpectingSuccess(
                ConfigReader.get("demo.username"), ConfigReader.get("demo.password")));
    }

    @When("I log in as {string} with password {string}")
    public void iLogInAsWithPassword(String username, String password) {
        ctx.login().login(username, password);
    }

    @Given("I am logged in with the demo account")
    public void iAmLoggedInWithTheDemoAccount() {
        iOpenCuraHealthcare();
        ctx.home().clickMakeAppointment();
        ctx.setLogin(new LoginPage(ctx.driver()).waitForLoad());
        iLogInWithTheDemoAccount();
    }

    @When("I choose {string} from the menu")
    public void iChooseFromTheMenu(String link) {
        new SideMenu(ctx.driver()).open().choose(link);
        switch (link) {
            case "History" -> ctx.setHistory(new HistoryPage(ctx.driver()).waitForLoad());
            case "Logout", "Home" -> ctx.setHome(new HomePage(ctx.driver()).waitForLoad());
            case "Login" -> ctx.setLogin(new LoginPage(ctx.driver()).waitForLoad());
            default -> throw new IllegalArgumentException("Unknown menu link: " + link);
        }
    }

    @Then("I am on the login page")
    public void iAmOnTheLoginPage() {
        assertTrue(new LoginPage(ctx.driver()).waitForLoad().isDisplayed(), "Login form is shown");
        assertTrue(ctx.driver().getCurrentUrl().contains("profile.php#login"), ctx.driver().getCurrentUrl());
    }

    @Then("I see the login hint {string}")
    public void iSeeTheLoginHint(String hint) {
        assertEquals(ctx.login().hint(), hint, "Login hint");
    }

    @Then("I see the login error {string}")
    public void iSeeTheLoginError(String error) {
        assertEquals(ctx.login().errorMessage(), error, "Login error");
    }

    @Then("I am on the appointment form")
    public void iAmOnTheAppointmentForm() {
        assertTrue(ctx.appointment().isDisplayed(), "Appointment form is shown");
        assertTrue(ctx.driver().getCurrentUrl().endsWith("#appointment"), ctx.driver().getCurrentUrl());
    }

    @Then("I am on the home page")
    public void iAmOnTheHomePage() {
        assertTrue(new HomePage(ctx.driver()).waitForLoad().isDisplayed(), "Make Appointment button is shown");
    }

    @Then("the menu offers {string}")
    public void theMenuOffers(String link) {
        assertTrue(new SideMenu(ctx.driver()).open().links().contains(link), "Menu has " + link);
    }
}
