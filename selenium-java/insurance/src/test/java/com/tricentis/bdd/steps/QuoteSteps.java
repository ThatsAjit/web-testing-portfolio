package com.tricentis.bdd.steps;

import com.tricentis.bdd.context.ScenarioContext;
import com.tricentis.pages.QuotePage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class QuoteSteps {

    /** Known-good data reused by the Given shortcuts. */
    static final Map<String, String> VALID_VEHICLE = Map.of(
            "make", "BMW", "engine performance", "150", "date of manufacture", "01/15/2020",
            "number of seats", "5", "fuel type", "Petrol", "list price", "45000",
            "license plate number", "BDD-1234", "annual mileage", "12000");

    static final Map<String, String> VALID_INSURANT = Map.of(
            "first name", "Jane", "last name", "Doe", "date of birth", "05/20/1985", "gender", "Female",
            "street address", "1 Main St", "country", "Germany", "zip code", "12345", "city", "Berlin",
            "occupation", "Employee", "hobbies", "Speeding");

    static final Map<String, String> VALID_PRODUCT = Map.of(
            "start date", "06/01/2027", "insurance sum", "7.000.000,00", "merit rating", "Bonus 1",
            "damage insurance", "Partial Coverage", "optional products", "Euro Protection", "courtesy car", "Yes");

    private final ScenarioContext ctx;

    public QuoteSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @Given("I open the automobile insurance form")
    public void iOpenTheAutomobileInsuranceForm() {
        ctx.setQuote(new QuotePage(ctx.driver()).open());
    }

    @Given("I have entered valid vehicle data")
    public void iHaveEnteredValidVehicleData() {
        ctx.quote().fill(VALID_VEHICLE);
    }

    @Given("I have entered valid insurant data")
    public void iHaveEnteredValidInsurantData() {
        ctx.quote().fill(VALID_INSURANT);
    }

    @Given("I have entered valid product data")
    public void iHaveEnteredValidProductData() {
        ctx.quote().fill(VALID_PRODUCT);
    }

    @When("I enter the vehicle data:")
    public void iEnterTheVehicleData(Map<String, String> form) {
        ctx.quote().fill(form);
    }

    @When("I enter the insurant data:")
    public void iEnterTheInsurantData(Map<String, String> form) {
        ctx.quote().fill(form);
    }

    @When("I enter the product data:")
    public void iEnterTheProductData(Map<String, String> form) {
        ctx.quote().fill(form);
    }

    @When("I enter the quote contact details:")
    public void iEnterTheQuoteContactDetails(Map<String, String> form) {
        ctx.quote().fill(form);
    }

    @When("I continue to the next step")
    public void iContinueToTheNextStep() {
        ctx.quote().next();
    }

    @When("I select the {string} price option")
    public void iSelectThePriceOption(String option) {
        ctx.quote().selectPriceOption(option);
    }

    @When("I send the e-mail")
    public void iSendTheEmail() {
        ctx.quote().sendEmail();
    }

    @Then("the make dropdown includes:")
    public void theMakeDropdownIncludes(List<String> expected) {
        List<String> makes = ctx.quote().makeOptions();
        for (String make : expected) {
            assertTrue(makes.contains(make), "Make " + make + " in " + makes);
        }
    }

    @Then("I am on the {string} step")
    public void iAmOnTheStep(String step) {
        ctx.quote().waitForStep(step);
        assertEquals(ctx.quote().currentStep(), step, "Current step");
    }

    @Then("the {string} field shows the error {string}")
    public void theFieldShowsTheError(String field, String error) {
        ctx.quote().waitForFieldError(field, error);
        assertEquals(ctx.quote().fieldError(field), error, "Error for " + field);
    }

    @Then("the price options are:")
    public void thePriceOptionsAre(List<String> expected) {
        assertEquals(ctx.quote().priceOptions(), expected, "Price options");
    }

    @Then("every price option shows a yearly price")
    public void everyPriceOptionShowsAYearlyPrice() {
        List<String> prices = ctx.quote().yearlyPrices();
        assertEquals(prices.size(), 4, "Four prices: " + prices);
        // Prices are formatted with thousands separators, e.g. 1,448.00
        assertTrue(prices.stream().allMatch(p -> p.matches("[0-9,]+(\\.[0-9]+)?")), "Numeric prices: " + prices);
    }

    @Then("I see the quote success message {string}")
    public void iSeeTheQuoteSuccessMessage(String message) {
        assertEquals(ctx.quote().successMessage(), message, "Success message");
    }
}
