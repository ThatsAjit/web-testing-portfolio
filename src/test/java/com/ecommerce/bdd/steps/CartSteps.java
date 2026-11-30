package com.ecommerce.bdd.steps;

import com.ecommerce.bdd.context.ScenarioContext;
import com.ecommerce.pages.CartPage;
import com.ecommerce.pages.HomePage;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;

import static org.testng.Assert.assertEquals;

public class CartSteps {

    private final ScenarioContext ctx;

    public CartSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @When("I open the cart")
    public void iOpenTheCart() {
        CartPage cart = ctx.product() != null
                ? ctx.product().openCart()
                : new HomePage(ctx.driver()).openCart();
        ctx.setCart(cart.waitForItems(ctx.addedProducts().size()));
        if (!ctx.addedProducts().isEmpty()) {
            ctx.setCartTotal(cart.total());
        }
    }

    @When("I delete {string} from the cart")
    public void iDeleteFromTheCart(String name) {
        ctx.cart().deleteItem(name);
        ctx.addedProducts().remove(name);
    }

    @Then("the cart contains only {string}")
    public void theCartContainsOnly(String name) {
        assertEquals(ctx.cart().itemNames(), List.of(name), "Cart rows");
    }

    @Then("the cart has {int} items")
    public void theCartHasItems(int count) {
        assertEquals(ctx.cart().itemCount(), count, "Cart rows");
    }

    @Then("the cart is empty")
    public void theCartIsEmpty() {
        assertEquals(ctx.cart().itemCount(), 0, "Cart rows");
    }

    @Then("each cart row shows the product's listed price")
    public void eachCartRowShowsTheProductsListedPrice() {
        List<String> expected = ctx.cart().itemNames().stream().map(n -> ctx.addedProducts().get(n)).toList();
        assertEquals(ctx.cart().itemPrices(), expected, "Row prices");
    }

    @Then("the cart total equals the sum of the item prices")
    public void theCartTotalEqualsTheSumOfTheItemPrices() {
        assertEquals(Integer.parseInt(ctx.cart().total()), ctx.expectedCartTotal(), "Cart total");
    }
}
