package com.ecommerce.tests;

import com.ecommerce.pages.HomePage;
import com.ecommerce.pages.ProductPage;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class ProductPageTests extends BaseTest {

    @Test(description = "Product page shows the same name and price as the catalog card")
    public void productDetailsMatchCatalog() {
        HomePage home = openStore();
        String expectedName = home.productNames().get(0);
        String expectedPrice = home.productPrices().get(0).replace("$", "");

        ProductPage product = home.openProduct(expectedName);

        assertEquals(product.name(), expectedName, "Product name");
        assertEquals(product.price(), expectedPrice, "Product price");
        assertFalse(product.description().isBlank(), "Description is shown");
        assertTrue(product.currentUrl().contains("prod.html?idp_="), product.currentUrl());
    }

    @Test(description = "Adding a product shows a confirmation alert")
    public void addToCartShowsConfirmation() {
        String alertText = openStore().openProduct("Nexus 6").addToCart();

        assertEquals(alertText, "Product added");
    }
}
