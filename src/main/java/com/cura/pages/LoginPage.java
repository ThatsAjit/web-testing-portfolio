package com.cura.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Login page (profile.php#login). The demo account is printed on the page itself. */
public class LoginPage extends BasePage {

    private static final By USERNAME = By.id("txt-username");
    private static final By PASSWORD = By.id("txt-password");
    private static final By LOGIN = By.id("btn-login");
    private static final By ERROR = By.cssSelector("p.text-danger");
    private static final By HINT = By.xpath("//p[contains(normalize-space(),'Please login to make appointment')]");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage waitForLoad() {
        waitForVisible(USERNAME);
        return this;
    }

    public boolean isDisplayed() {
        return !driver.findElements(USERNAME).isEmpty() && driver.findElement(USERNAME).isDisplayed();
    }

    public String hint() {
        return text(HINT);
    }

    /** Submits the form; the caller decides whether to expect the appointment page or an error. */
    public void login(String username, String password) {
        jsSetValue(USERNAME, username);
        jsSetValue(PASSWORD, password);
        jsClick(LOGIN);
    }

    public AppointmentPage loginExpectingSuccess(String username, String password) {
        login(username, password);
        return new AppointmentPage(driver).waitForLoad();
    }

    public String errorMessage() {
        return text(ERROR);
    }
}
