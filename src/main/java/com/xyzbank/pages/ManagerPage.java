package com.xyzbank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

/** Bank Manager area (#/manager): Add Customer, Open Account and Customers tabs. */
public class ManagerPage extends BasePage {

    private static final By ADD_CUSTOMER_TAB = By.cssSelector("button[ng-click='addCust()']");
    private static final By OPEN_ACCOUNT_TAB = By.cssSelector("button[ng-click='openAccount()']");
    private static final By CUSTOMERS_TAB = By.cssSelector("button[ng-click='showCust()']");

    private static final By FIRST_NAME = By.cssSelector("input[ng-model='fName']");
    private static final By LAST_NAME = By.cssSelector("input[ng-model='lName']");
    private static final By POST_CODE = By.cssSelector("input[ng-model='postCd']");
    private static final By ADD_CUSTOMER_SUBMIT = By.cssSelector("form button[type='submit']");

    private static final By CUSTOMER_SELECT = By.id("userSelect");
    private static final By CURRENCY_SELECT = By.id("currency");
    private static final By PROCESS = By.cssSelector("form button[type='submit']");

    private static final By HOME = By.cssSelector("button.home");

    public ManagerPage(WebDriver driver) {
        super(driver);
    }

    public ManagerPage waitForLoad() {
        waitForVisible(ADD_CUSTOMER_TAB);
        return this;
    }

    /** Adds a customer and returns the alert text, e.g. "Customer added successfully with customer id :6". */
    public String addCustomer(String firstName, String lastName, String postCode) {
        click(ADD_CUSTOMER_TAB);
        type(FIRST_NAME, firstName);
        type(LAST_NAME, lastName);
        type(POST_CODE, postCode);
        click(ADD_CUSTOMER_SUBMIT);
        return acceptAlert();
    }

    /** Opens an account and returns the alert text, e.g. "Account created successfully with account Number :1016". */
    public String openAccount(String customerFullName, String currency) {
        click(OPEN_ACCOUNT_TAB);
        new Select(waitForVisible(CUSTOMER_SELECT)).selectByVisibleText(customerFullName);
        new Select(waitForVisible(CURRENCY_SELECT)).selectByVisibleText(currency);
        click(PROCESS);
        return acceptAlert();
    }

    public CustomersPage openCustomers() {
        click(CUSTOMERS_TAB);
        return new CustomersPage(driver).waitForLoad();
    }

    public LoginPage home() {
        click(HOME);
        return new LoginPage(driver);
    }
}
