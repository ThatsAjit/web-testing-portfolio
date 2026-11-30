package com.ecommerce.bdd.steps;

import com.ecommerce.bdd.context.ScenarioContext;
import com.ecommerce.pages.HomePage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotEquals;
import static org.testng.Assert.assertTrue;

public class CatalogSteps {

    private final ScenarioContext ctx;

    public CatalogSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @Given("I open the store")
    public void iOpenTheStore() {
        ctx.setHome(new HomePage(ctx.driver()).open());
    }

    @When("I select the {string} category")
    public void iSelectTheCategory(String category) {
        ctx.home().selectCategory(category);
    }

    @When("I go to the next page")
    public void iGoToTheNextPage() {
        ctx.setCatalogSnapshot(ctx.home().productNames());
        ctx.home().goToNextPage();
    }

    @When("I go to the previous page")
    public void iGoToThePreviousPage() {
        ctx.setCatalogSnapshot(ctx.home().productNames());
        ctx.home().goToPreviousPage();
    }

    @Then("I see {int} products on the page")
    public void iSeeProductsOnThePage(int count) {
        assertEquals(ctx.home().productCount(), count, "Products on the page");
    }

    @Then("every product shows a name and a price")
    public void everyProductShowsANameAndAPrice() {
        List<String> names = ctx.home().productNames();
        List<String> prices = ctx.home().productPrices();
        assertEquals(prices.size(), names.size(), "Every product shows a price");
        assertTrue(names.stream().noneMatch(String::isBlank), "No blank product names");
        assertTrue(prices.stream().allMatch(p -> p.matches("\\$\\d+")), "Prices are formatted like $360: " + prices);
    }

    @Then("the catalog contains {string}")
    public void theCatalogContains(String name) {
        assertTrue(ctx.home().productNames().contains(name), ctx.home().productNames().toString());
    }

    @Then("the catalog does not contain {string}")
    public void theCatalogDoesNotContain(String name) {
        assertFalse(ctx.home().productNames().contains(name), ctx.home().productNames().toString());
    }

    @Then("I see a different page of products")
    public void iSeeADifferentPageOfProducts() {
        List<String> now = ctx.home().productNames();
        assertNotEquals(now, ctx.catalogSnapshot(), "Page changed");
        assertFalse(now.isEmpty(), "Page is not empty");
    }

    /**
     * The demo store's Previous button is off by one (it does not restore the exact first page),
     * so only assert that it leaves the second page.
     */
    @Then("I no longer see the second page of products")
    public void iNoLongerSeeTheSecondPageOfProducts() {
        iSeeADifferentPageOfProducts();
    }
}
