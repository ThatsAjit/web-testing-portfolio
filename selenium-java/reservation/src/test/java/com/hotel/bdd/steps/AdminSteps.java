package com.hotel.bdd.steps;

import com.hotel.bdd.context.ScenarioContext;
import com.hotel.config.ConfigReader;
import com.hotel.pages.AdminPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;

import static org.testng.Assert.assertTrue;

public class AdminSteps {

    private final ScenarioContext ctx;

    public AdminSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @Given("I open the admin login")
    public void iOpenTheAdminLogin() {
        ctx.setAdmin(new AdminPage(ctx.driver()).openLogin());
    }

    @When("I log in as the demo admin")
    public void iLogInAsTheDemoAdmin() {
        ctx.admin().loginExpectingRooms(ConfigReader.get("demo.username"), ConfigReader.get("demo.password"));
    }

    @When("I log in as {string} with password {string}")
    public void iLogInAsWithPassword(String username, String password) {
        ctx.admin().login(username, password);
    }

    @When("I create a room with a unique number, type {string}, price {int} and the {string} feature")
    public void iCreateARoom(String type, int price, String feature) {
        String number = String.valueOf(1000 + (System.currentTimeMillis() / 1000) % 9000);
        ctx.admin().createRoom(number, type, true, price, List.of(feature));
        ctx.setNewRoomNumber(number);
    }

    @When("I log out")
    public void iLogOut() {
        ctx.setHome(ctx.admin().logout());
    }

    @Then("I am on the hotel front page")
    public void iAmOnTheHotelFrontPage() {
        assertTrue(ctx.home().isDisplayed(), "Room cards shown on the front page");
    }

    @Then("I am on the rooms administration")
    public void iAmOnTheRoomsAdministration() {
        assertTrue(ctx.admin().isOnRooms(), ctx.driver().getCurrentUrl());
    }

    @Then("at least {int} room is administered")
    public void atLeastRoomIsAdministered(int min) {
        assertTrue(ctx.admin().roomCount() >= min, "Rooms: " + ctx.admin().roomCount());
    }

    @Then("the admin menu includes:")
    public void theAdminMenuIncludes(List<String> expected) {
        List<String> links = ctx.admin().navLinks();
        for (String link : expected) {
            assertTrue(links.contains(link), link + " in " + links);
        }
    }

    @Then("I am still on the admin login")
    public void iAmStillOnTheAdminLogin() {
        assertTrue(ctx.admin().isLoginDisplayed(), "Login form shown");
        assertTrue(ctx.driver().getCurrentUrl().endsWith("/admin"), ctx.driver().getCurrentUrl());
    }

    @Then("the room list includes the new room with type {string} and price {int}")
    public void theRoomListIncludesTheNewRoom(String type, int price) {
        String expected = ctx.newRoomNumber() + " " + type + " true " + price;
        assertTrue(ctx.admin().roomRows().stream().anyMatch(r -> r.startsWith(expected)),
                expected + " in " + ctx.admin().roomRows());
    }
}
