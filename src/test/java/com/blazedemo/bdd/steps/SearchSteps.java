package com.blazedemo.bdd.steps;

import com.blazedemo.bdd.context.ScenarioContext;
import com.blazedemo.pages.HomePage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class SearchSteps {

    private final ScenarioContext ctx;

    public SearchSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @Given("I open the travel agency")
    public void iOpenTheTravelAgency() {
        ctx.setHome(new HomePage(ctx.driver()).open());
    }

    @When("I search flights from {string} to {string}")
    public void iSearchFlightsFromTo(String from, String to) {
        ctx.setFlights(ctx.home().findFlights(from, to));
    }

    @Then("the departure cities are:")
    public void theDepartureCitiesAre(List<String> expected) {
        assertEquals(ctx.home().departureCities(), expected, "Departure cities");
    }

    @Then("the destination cities are:")
    public void theDestinationCitiesAre(List<String> expected) {
        assertEquals(ctx.home().destinationCities(), expected, "Destination cities");
    }

    @Then("I see the heading {string}")
    public void iSeeTheHeading(String heading) {
        assertEquals(ctx.flights().heading(), heading, "Results heading");
    }

    @Then("I see {int} flights")
    public void iSeeFlights(int count) {
        assertEquals(ctx.flights().flightCount(), count, "Flights listed");
    }

    @Then("every flight has a flight number, an airline, departure and arrival times and a price")
    public void everyFlightHasAllColumns() {
        List<List<String>> flights = ctx.flights().flights();
        assertTrue(!flights.isEmpty(), "At least one flight");
        for (List<String> f : flights) {
            assertEquals(f.size(), 5, "Columns in " + f);
            assertTrue(f.get(0).matches("\\d+"), "Flight number: " + f);
            assertTrue(!f.get(1).isBlank(), "Airline: " + f);
            assertTrue(f.get(2).matches("\\d{1,2}:\\d{2} [AP]M"), "Departs: " + f);
            assertTrue(f.get(3).matches("\\d{1,2}:\\d{2} [AP]M"), "Arrives: " + f);
            assertTrue(f.get(4).matches("\\$\\d+\\.\\d{2}"), "Price: " + f);
        }
    }
}
