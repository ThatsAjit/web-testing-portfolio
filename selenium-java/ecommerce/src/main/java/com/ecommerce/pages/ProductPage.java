package com.ecommerce.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Product detail page (prod.html?idp_=N). */
public class ProductPage extends BasePage {

    private static final By NAME = By.cssSelector("#tbodyid h2.name");
    private static final By PRICE = By.cssSelector("#tbodyid h3.price-container");
    private static final By ADD_TO_CART = By.cssSelector("#tbodyid a.btn-success");
    private static final By DESCRIPTION = By.id("more-information");
    private static final By CART_LINK = By.id("cartur");

    public ProductPage(WebDriver driver) {
        super(driver);
    }

    public ProductPage waitForLoad() {
        waitForVisible(NAME);
        waitForVisible(ADD_TO_CART);
        return this;
    }

    public String name() {
        return text(NAME);
    }

    /** Returns the numeric price only, e.g. "360" from "$360 *includes tax". */
    public String price() {
        return text(PRICE).replaceAll("[^0-9]", "");
    }

    public String description() {
        return text(DESCRIPTION);
    }

    /** Clicks Add to cart and returns the confirmation alert text. */
    public String addToCart() {
        click(ADD_TO_CART);
        return acceptAlert();
    }

    public CartPage openCart() {
        click(CART_LINK);
        return new CartPage(driver);
    }
}
