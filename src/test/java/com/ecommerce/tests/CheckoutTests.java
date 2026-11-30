package com.ecommerce.tests;

import com.ecommerce.pages.CartPage;
import com.ecommerce.pages.HomePage;
import com.ecommerce.pages.ProductPage;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class CheckoutTests extends BaseTest {

    private CartPage cartWithOneItem(String productName) {
        ProductPage product = openStore().openProduct(productName);
        product.addToCart();
        return product.openCart().waitForItems(1);
    }

    @Test(description = "Place Order modal shows the cart total")
    public void orderModalShowsTotal() {
        CartPage cart = cartWithOneItem("Nexus 6");
        String total = cart.total();

        cart.openOrderModal();

        assertEquals(cart.modalTotal(), total, "Modal total matches cart total");
    }

    @Test(description = "Completing the order form shows a purchase confirmation with the right amount")
    public void successfulPurchaseShowsConfirmation() {
        CartPage cart = cartWithOneItem("Nexus 6");
        String total = cart.total();

        cart.openOrderModal()
                .fillOrderForm("Test User", "USA", "Austin", "4111111111111111", "12", "2027")
                .clickPurchase();

        assertTrue(cart.isConfirmationVisible(), "Confirmation dialog is shown");
        assertEquals(cart.confirmationTitle(), "Thank you for your purchase!");
        String details = cart.confirmationDetails();
        assertTrue(details.contains("Amount: " + total + " USD"), details);
        assertTrue(details.contains("Name: Test User"), details);
        assertTrue(details.contains("Card Number: 4111111111111111"), details);

        HomePage home = cart.confirmPurchase();
        assertTrue(home.currentUrl().contains("index.html"), "Back on the store front after OK");
    }

    @Test(description = "Purchase without name and card is rejected")
    public void purchaseWithoutRequiredFieldsIsRejected() {
        CartPage cart = cartWithOneItem("Nexus 6");

        cart.openOrderModal().clickPurchase();
        String alertText = cart.acceptAlert();

        assertEquals(alertText, "Please fill out Name and Creditcard.");
    }
}
