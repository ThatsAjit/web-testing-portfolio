package com.cura.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Appointment Confirmation page (appointment.php#summary). */
public class ConfirmationPage extends BasePage {

    private static final By TITLE = By.xpath("//h2[normalize-space()='Appointment Confirmation']");
    private static final By GO_HOME = By.xpath("//a[normalize-space()='Go to Homepage']");

    public ConfirmationPage(WebDriver driver) {
        super(driver);
    }

    public ConfirmationPage waitForLoad() {
        waitForVisible(TITLE);
        return this;
    }

    public boolean isDisplayed() {
        return !driver.findElements(TITLE).isEmpty();
    }

    /** facility, hospital_readmission, program, visit_date or comment. */
    public String field(String id) {
        return driver.findElement(By.cssSelector("#summary #" + id)).getText().trim();
    }

    public HomePage goToHomepage() {
        jsClick(GO_HOME);
        return new HomePage(driver).waitForLoad();
    }
}
