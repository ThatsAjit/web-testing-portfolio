package com.xyzbank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

/** Customer login (#/customer): pick a name from the dropdown and press Login. */
public class CustomerLoginPage extends BasePage {

    private static final By USER_SELECT = By.id("userSelect");
    private static final By LOGIN_BUTTON = By.cssSelector("button[type='submit']");

    public CustomerLoginPage(WebDriver driver) {
        super(driver);
    }

    public CustomerLoginPage waitForLoad() {
        waitForVisible(USER_SELECT);
        return this;
    }

    public boolean isDisplayed() {
        return waitForVisible(USER_SELECT).isDisplayed();
    }

    public List<String> customerNames() {
        return new Select(waitForVisible(USER_SELECT)).getOptions().stream()
                .map(o -> o.getText().trim())
                .filter(t -> !t.startsWith("---"))
                .toList();
    }

    public CustomerLoginPage selectCustomer(String fullName) {
        new Select(waitForVisible(USER_SELECT)).selectByVisibleText(fullName);
        return this;
    }

    public AccountPage login() {
        click(LOGIN_BUTTON);
        return new AccountPage(driver).waitForLoad();
    }

    public AccountPage loginAs(String fullName) {
        return selectCustomer(fullName).login();
    }
}
