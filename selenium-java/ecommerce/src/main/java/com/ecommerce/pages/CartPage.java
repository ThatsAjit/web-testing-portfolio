package com.ecommerce.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/** Shopping cart (cart.html) including the Place Order modal and purchase confirmation. */
public class CartPage extends BasePage {

    private static final By ROWS = By.cssSelector("#tbodyid tr.success");
    private static final By ROW_NAMES = By.cssSelector("#tbodyid tr.success td:nth-child(2)");
    private static final By ROW_PRICES = By.cssSelector("#tbodyid tr.success td:nth-child(3)");
    private static final By TOTAL = By.id("totalp");
    private static final By PLACE_ORDER = By.cssSelector("button[data-target='#orderModal']");

    private static final By ORDER_MODAL = By.id("orderModal");
    private static final By NAME = By.id("name");
    private static final By COUNTRY = By.id("country");
    private static final By CITY = By.id("city");
    private static final By CARD = By.id("card");
    private static final By MONTH = By.id("month");
    private static final By YEAR = By.id("year");
    private static final By MODAL_TOTAL = By.id("totalm");
    private static final By PURCHASE = By.cssSelector("#orderModal button.btn-primary");

    private static final By CONFIRMATION = By.cssSelector(".sweet-alert.visible");
    private static final By CONFIRMATION_TITLE = By.cssSelector(".sweet-alert.visible h2");
    private static final By CONFIRMATION_DETAILS = By.cssSelector(".sweet-alert.visible p");
    private static final By CONFIRMATION_OK = By.cssSelector(".sweet-alert.visible button.confirm");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    /** The cart is populated asynchronously; wait until the expected number of rows is rendered. */
    public CartPage waitForItems(int expectedCount) {
        waitUntil(d -> d.findElements(ROWS).size() == expectedCount);
        if (expectedCount > 0) {
            waitUntil(d -> !d.findElement(TOTAL).getText().isBlank());
        }
        return this;
    }

    public List<String> itemNames() {
        return driver.findElements(ROW_NAMES).stream().map(e -> e.getText().trim()).toList();
    }

    public List<String> itemPrices() {
        return driver.findElements(ROW_PRICES).stream().map(e -> e.getText().trim()).toList();
    }

    public int itemCount() {
        return driver.findElements(ROWS).size();
    }

    public String total() {
        return text(TOTAL);
    }

    public CartPage deleteItem(String name) {
        int before = itemCount();
        click(By.xpath("//tr[contains(@class,'success')][td[normalize-space()='" + name + "']]//a[normalize-space()='Delete']"));
        waitUntil(d -> d.findElements(ROWS).size() == before - 1);
        return this;
    }

    public CartPage openOrderModal() {
        click(PLACE_ORDER);
        waitForVisible(ORDER_MODAL);
        waitForVisible(NAME);
        return this;
    }

    public String modalTotal() {
        return text(MODAL_TOTAL).replace("Total:", "").trim();
    }

    public CartPage fillOrderForm(String name, String country, String city, String card, String month, String year) {
        type(NAME, name);
        type(COUNTRY, country);
        type(CITY, city);
        type(CARD, card);
        type(MONTH, month);
        type(YEAR, year);
        return this;
    }

    public CartPage clickPurchase() {
        click(PURCHASE);
        return this;
    }

    public boolean isConfirmationVisible() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(CONFIRMATION)).isDisplayed();
    }

    public String confirmationTitle() {
        return text(CONFIRMATION_TITLE);
    }

    public String confirmationDetails() {
        return text(CONFIRMATION_DETAILS);
    }

    public HomePage confirmPurchase() {
        click(CONFIRMATION_OK);
        wait.until(ExpectedConditions.urlContains("index.html"));
        return new HomePage(driver).waitForProducts();
    }
}
