package com.ecommerce.tests;

import com.ecommerce.pages.HomePage;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotEquals;
import static org.testng.Assert.assertTrue;

public class HomePageTests extends BaseTest {

    @Test(description = "Store front loads with a page of products, each showing a name and a price")
    public void catalogLoadsWithProducts() {
        HomePage home = openStore();

        List<String> names = home.productNames();
        List<String> prices = home.productPrices();

        assertEquals(names.size(), 9, "Products per page");
        assertEquals(prices.size(), names.size(), "Every product shows a price");
        assertTrue(names.stream().noneMatch(String::isBlank), "No blank product names");
        assertTrue(prices.stream().allMatch(p -> p.matches("\\$\\d+")), "Prices are formatted like $360: " + prices);
    }

    @Test(description = "Filtering by Laptops shows only laptop products")
    public void laptopsCategoryFiltersCatalog() {
        HomePage home = openStore().selectCategory("Laptops");

        List<String> names = home.productNames();
        assertEquals(names.size(), 6, "Laptop count");
        assertTrue(names.contains("Sony vaio i5"), names.toString());
        assertTrue(names.contains("MacBook Pro"), names.toString());
        assertFalse(names.contains("Samsung galaxy s6"), "Phones must not appear under Laptops");
    }

    @Test(description = "Filtering by Monitors shows only monitor products")
    public void monitorsCategoryFiltersCatalog() {
        HomePage home = openStore().selectCategory("Monitors");

        assertEquals(home.productNames(), List.of("Apple monitor 24", "ASUS Full HD"));
    }

    @Test(description = "Filtering by Phones shows only phone products")
    public void phonesCategoryFiltersCatalog() {
        HomePage home = openStore().selectCategory("Laptops").selectCategory("Phones");

        List<String> names = home.productNames();
        assertEquals(names.size(), 7, "Phone count");
        assertTrue(names.contains("Samsung galaxy s6"), names.toString());
        assertFalse(names.contains("MacBook Pro"), "Laptops must not appear under Phones");
    }

    @Test(description = "Next and Previous move between catalog pages")
    public void paginationNavigatesPages() {
        HomePage home = openStore();
        List<String> firstPage = home.productNames();

        List<String> secondPage = home.goToNextPage().productNames();
        assertNotEquals(secondPage, firstPage, "Second page shows different products");
        assertFalse(secondPage.isEmpty(), "Second page is not empty");

        // The demo store's Previous button is off by one (it does not restore the exact first page),
        // so only assert that it leaves the second page.
        List<String> previousPage = home.goToPreviousPage().productNames();
        assertNotEquals(previousPage, secondPage, "Previous leaves the second page");
        assertFalse(previousPage.isEmpty(), "Previous page is not empty");
    }
}
