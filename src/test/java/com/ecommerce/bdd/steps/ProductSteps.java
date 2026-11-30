package com.ecommerce.bdd.steps;

import com.ecommerce.bdd.context.ScenarioContext;
import com.ecommerce.pages.HomePage;
import com.ecommerce.pages.ProductPage;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class ProductSteps {

    private final ScenarioContext ctx;

    public ProductSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @When("I open the first product")
    public void iOpenTheFirstProduct() {
        String name = ctx.home().productNames().get(0);
        String price = ctx.home().productPrices().get(0).replace("$", "");
        ctx.rememberCatalogCard(name, price);
        ctx.setProduct(ctx.home().openProduct(name));
    }

    @When("I open the product {string}")
    public void iOpenTheProduct(String name) {
        ctx.setProduct(ctx.home().openProduct(name));
    }

    @When("I add it to the cart")
    public void iAddItToTheCart() {
        ProductPage product = ctx.product();
        ctx.addedProducts().put(product.name(), product.price());
        ctx.setLastAlert(product.addToCart());
    }

    /** Opens the store front, opens the named product and adds it, remembering its price for cart checks. */
    @When("I add the product {string} to the cart")
    public void iAddTheProductToTheCart(String name) {
        ctx.setHome(new HomePage(ctx.driver()).open());
        iOpenTheProduct(name);
        iAddItToTheCart();
    }

    @Then("the product name and price match the catalog card")
    public void theProductNameAndPriceMatchTheCatalogCard() {
        assertEquals(ctx.product().name(), ctx.catalogCardName(), "Product name");
        assertEquals(ctx.product().price(), ctx.catalogCardPrice(), "Product price");
        assertTrue(ctx.product().currentUrl().contains("prod.html?idp_="), ctx.product().currentUrl());
    }

    @Then("the product description is shown")
    public void theProductDescriptionIsShown() {
        assertFalse(ctx.product().description().isBlank(), "Description is shown");
    }

    @Then("I see the alert {string}")
    public void iSeeTheAlert(String expected) {
        assertEquals(ctx.lastAlert(), expected, "Alert text");
    }
}
