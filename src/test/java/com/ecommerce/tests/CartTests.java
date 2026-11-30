package com.ecommerce.tests;

import com.ecommerce.pages.CartPage;
import com.ecommerce.pages.HomePage;
import com.ecommerce.pages.ProductPage;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.assertEquals;

public class CartTests extends BaseTest {

    @Test(description = "A product added from its detail page appears in the cart with the right price and total")
    public void addedProductAppearsInCart() {
        ProductPage product = openStore().openProduct("Samsung galaxy s6");
        String price = product.price();
        product.addToCart();

        CartPage cart = product.openCart().waitForItems(1);

        assertEquals(cart.itemNames(), List.of("Samsung galaxy s6"));
        assertEquals(cart.itemPrices(), List.of(price));
        assertEquals(cart.total(), price, "Total equals the single item price");
    }

    @Test(description = "Cart total is the sum of all items added")
    public void cartTotalIsSumOfItems() {
        HomePage home = openStore();
        ProductPage first = home.openProduct("Samsung galaxy s6");
        int firstPrice = Integer.parseInt(first.price());
        first.addToCart();

        ProductPage second = new HomePage(driver).open().openProduct("Nokia lumia 1520");
        int secondPrice = Integer.parseInt(second.price());
        second.addToCart();

        CartPage cart = second.openCart().waitForItems(2);

        assertEquals(cart.itemCount(), 2);
        assertEquals(Integer.parseInt(cart.total()), firstPrice + secondPrice, "Total = sum of items");
    }

    @Test(description = "Deleting an item removes it from the cart and updates the total")
    public void deleteItemUpdatesCart() {
        ProductPage first = openStore().openProduct("Samsung galaxy s6");
        first.addToCart();
        ProductPage second = new HomePage(driver).open().openProduct("Nokia lumia 1520");
        String secondPrice = second.price();
        second.addToCart();

        CartPage cart = second.openCart().waitForItems(2).deleteItem("Samsung galaxy s6");

        assertEquals(cart.itemNames(), List.of("Nokia lumia 1520"));
        assertEquals(cart.total(), secondPrice, "Total after delete");
    }

    @Test(description = "A fresh session has an empty cart")
    public void newSessionHasEmptyCart() {
        CartPage cart = openStore().openCart().waitForItems(0);

        assertEquals(cart.itemCount(), 0);
    }
}
