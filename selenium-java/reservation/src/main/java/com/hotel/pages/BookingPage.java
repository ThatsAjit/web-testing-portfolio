package com.hotel.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.Map;

/** Room booking page (/reservation/{id}?checkin=...&checkout=...): details, calendar, price summary, guest form. */
public class BookingPage extends BasePage {

    private static final By TITLE = By.cssSelector("h1");
    private static final By DESCRIPTION_HEADING = By.xpath("//*[self::h2 or self::h3][normalize-space()='Room Description']");
    private static final By PRICE_SUMMARY = By.xpath("//*[self::h2 or self::h3][normalize-space()='Price Summary']/ancestor::div[contains(@class,'card')][1]");
    private static final By RESERVE_NOW = By.xpath("//button[normalize-space()='Reserve Now']");
    private static final By CANCEL = By.xpath("//button[normalize-space()='Cancel']");
    private static final By FIRST_NAME = By.cssSelector("input[name='firstname']");
    private static final By LAST_NAME = By.cssSelector("input[name='lastname']");
    private static final By EMAIL = By.cssSelector("input[name='email']");
    private static final By PHONE = By.cssSelector("input[name='phone']");
    private static final By ERRORS = By.cssSelector(".alert-danger");
    private static final By CONFIRMED = By.xpath("//*[self::h1 or self::h2 or self::h3 or self::h4][normalize-space()='Booking Confirmed']");

    public BookingPage(WebDriver driver) {
        super(driver);
    }

    public BookingPage waitForLoad() {
        waitForVisible(TITLE);
        waitForVisible(RESERVE_NOW);
        return this;
    }

    public String roomTitle() {
        return text(TITLE);
    }

    public boolean hasDescription() {
        return !driver.findElements(DESCRIPTION_HEADING).isEmpty();
    }

    public String priceSummary() {
        return text(PRICE_SUMMARY);
    }

    /** Opens the guest details form (the button is labelled Reserve Now both before and inside the form). */
    public BookingPage clickReserveNow() {
        jsClickReserveNow();
        waitForVisible(FIRST_NAME);
        return this;
    }

    /** The page has a fixed navbar that can cover a scrolled-to button, so the click goes through JavaScript. */
    private void jsClickReserveNow() {
        WebElement button = waitForVisible(RESERVE_NOW);
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", button);
    }

    /** Keys: first name, last name, e-mail, phone. */
    public BookingPage fillGuestDetails(Map<String, String> form) {
        if (form.containsKey("first name")) {
            type(FIRST_NAME, form.get("first name"));
        }
        if (form.containsKey("last name")) {
            type(LAST_NAME, form.get("last name"));
        }
        if (form.containsKey("e-mail")) {
            type(EMAIL, form.get("e-mail"));
        }
        if (form.containsKey("phone")) {
            type(PHONE, form.get("phone"));
        }
        return this;
    }

    /** Submits the guest form; either a confirmation or a validation box follows. */
    public BookingPage confirm() {
        jsClickReserveNow();
        waitUntil(d -> !d.findElements(CONFIRMED).isEmpty() || !d.findElements(ERRORS).isEmpty());
        return this;
    }

    public BookingPage cancel() {
        WebElement button = waitForVisible(CANCEL);
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", button);
        waitUntil(d -> d.findElements(FIRST_NAME).isEmpty());
        return this;
    }

    public boolean isGuestFormVisible() {
        return !driver.findElements(FIRST_NAME).isEmpty() && driver.findElement(FIRST_NAME).isDisplayed();
    }

    public boolean isReserveNowVisible() {
        return driver.findElements(RESERVE_NOW).stream().anyMatch(WebElement::isDisplayed);
    }

    public boolean isConfirmed() {
        return !driver.findElements(CONFIRMED).isEmpty();
    }

    /** Text of the confirmation card, which includes "Booking Confirmed" and the dates. */
    public String confirmationText() {
        return waitForVisible(CONFIRMED).findElement(By.xpath("./ancestor::div[contains(@class,'card')][1]")).getText();
    }

    public List<String> errors() {
        waitForVisible(ERRORS);
        return List.of(driver.findElement(ERRORS).getText().split("\\R"));
    }

    public boolean pageContains(String text) {
        return driver.findElement(By.tagName("body")).getText().contains(text);
    }

    public void waitForText(String text) {
        waitUntil(d -> pageContains(text));
    }
}
