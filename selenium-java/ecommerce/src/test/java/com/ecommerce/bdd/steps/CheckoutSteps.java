package com.ecommerce.bdd.steps;

import com.ecommerce.bdd.context.ScenarioContext;
import com.ecommerce.pages.HomePage;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class CheckoutSteps {

    private final ScenarioContext ctx;

    public CheckoutSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @When("I click Place Order")
    public void iClickPlaceOrder() {
        ctx.cart().openOrderModal();
    }

    @When("I fill the order form with:")
    public void iFillTheOrderFormWith(Map<String, String> form) {
        ctx.cart().fillOrderForm(
                form.get("name"), form.get("country"), form.get("city"),
                form.get("card"), form.get("month"), form.get("year"));
    }

    @When("I click Purchase")
    public void iClickPurchase() {
        ctx.cart().clickPurchase();
        // Either a confirmation dialog (valid form) or a JS alert (missing fields) follows.
        if (ctx.cart().isJsAlertPresent()) {
            ctx.setLastAlert(ctx.cart().acceptAlert());
        }
    }

    @When("I confirm the purchase")
    public void iConfirmThePurchase() {
        HomePage home = ctx.cart().confirmPurchase();
        ctx.setHome(home);
    }

    @Then("the order form shows the cart total")
    public void theOrderFormShowsTheCartTotal() {
        assertEquals(ctx.cart().modalTotal(), ctx.cartTotal(), "Modal total");
    }

    @Then("I see the purchase confirmation {string}")
    public void iSeeThePurchaseConfirmation(String title) {
        assertTrue(ctx.cart().isConfirmationVisible(), "Confirmation dialog is shown");
        assertEquals(ctx.cart().confirmationTitle(), title, "Confirmation title");
    }

    @Then("the confirmation shows the cart total, {string} and card {string}")
    public void theConfirmationShowsTheCartTotalNameAndCard(String name, String card) {
        String details = ctx.cart().confirmationDetails();
        assertTrue(details.contains("Amount: " + ctx.cartTotal() + " USD"), details);
        assertTrue(details.contains("Name: " + name), details);
        assertTrue(details.contains("Card Number: " + card), details);
    }

    @Then("I am back on the store front")
    public void iAmBackOnTheStoreFront() {
        assertTrue(ctx.home().currentUrl().contains("index.html"), ctx.home().currentUrl());
    }
}
