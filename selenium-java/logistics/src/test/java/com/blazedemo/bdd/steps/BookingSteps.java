package com.blazedemo.bdd.steps;

import com.blazedemo.bdd.context.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class BookingSteps {

    private final ScenarioContext ctx;

    public BookingSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @When("I choose flight {int}")
    public void iChooseFlight(int index) {
        ctx.setPurchase(ctx.flights().chooseFlight(index));
    }

    @When("I purchase the flight with:")
    public void iPurchaseTheFlightWith(Map<String, String> form) {
        ctx.setConfirmation(ctx.purchase().fill(form).purchase());
    }

    @When("I purchase the flight with an empty form")
    public void iPurchaseTheFlightWithAnEmptyForm() {
        ctx.setConfirmation(ctx.purchase().purchase());
    }

    @When("I tick Remember me")
    public void iTickRememberMe() {
        ctx.purchase().setRememberMe(true);
    }

    @Then("I see the reservation message {string}")
    public void iSeeTheReservationMessage(String fragment) {
        assertTrue(ctx.purchase().heading().contains(fragment), ctx.purchase().heading());
    }

    /** The demo always shows the same static summary, so only the presence of the fields is asserted. */
    @Then("the reservation summary shows the airline, flight number, price and total cost")
    public void theReservationSummaryShowsTheFields() {
        Map<String, String> summary = ctx.purchase().summary();
        for (String key : List.of("Airline", "Flight Number", "Price", "Total Cost")) {
            assertTrue(summary.containsKey(key) && !summary.get(key).isBlank(), key + " in " + summary);
        }
        assertTrue(summary.get("Total Cost").matches("\\d+(\\.\\d+)?"), "Total Cost: " + summary.get("Total Cost"));
    }

    @Then("the card types are:")
    public void theCardTypesAre(List<String> expected) {
        assertEquals(ctx.purchase().cardTypes(), expected, "Card types");
    }

    @Then("Remember me is ticked")
    public void rememberMeIsTicked() {
        assertTrue(ctx.purchase().isRememberMeTicked(), "Remember me ticked");
    }

    @Then("I see the confirmation {string}")
    public void iSeeTheConfirmation(String title) {
        assertEquals(ctx.confirmation().title(), title, "Confirmation title");
    }

    @Then("the confirmation shows:")
    public void theConfirmationShows(Map<String, String> expected) {
        Map<String, String> details = ctx.confirmation().details();
        expected.forEach((key, value) -> assertEquals(details.get(key), value, key + " in " + details));
    }

    @Then("the confirmation has a numeric Id and a Date")
    public void theConfirmationHasANumericIdAndADate() {
        Map<String, String> details = ctx.confirmation().details();
        assertTrue(details.getOrDefault("Id", "").matches("\\d+"), "Id: " + details.get("Id"));
        assertTrue(!details.getOrDefault("Date", "").isBlank(), "Date present: " + details);
    }
}
