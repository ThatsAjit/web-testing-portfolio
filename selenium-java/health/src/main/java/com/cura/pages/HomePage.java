package com.cura.pages;

import com.cura.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** CURA home page with the Make Appointment button and the slide-out menu. */
public class HomePage extends BasePage {

    private static final By MAKE_APPOINTMENT = By.id("btn-make-appointment");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open() {
        driver.get(ConfigReader.baseUrl() + "/");
        return waitForLoad();
    }

    public HomePage waitForLoad() {
        waitForVisible(MAKE_APPOINTMENT);
        return this;
    }

    public boolean isDisplayed() {
        return !driver.findElements(MAKE_APPOINTMENT).isEmpty() && driver.findElement(MAKE_APPOINTMENT).isDisplayed();
    }

    /** Clicking Make Appointment opens the login page when logged out, or the appointment form when logged in. */
    public void clickMakeAppointment() {
        jsClick(MAKE_APPOINTMENT);
    }
}
