package com.xyzbank.pages;

import com.xyzbank.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;

/** Landing page (#/login) with the Customer Login and Bank Manager Login buttons. */
public class LoginPage extends BasePage {

    private static final By CUSTOMER_LOGIN = By.cssSelector("button[ng-click='customer()']");
    private static final By MANAGER_LOGIN = By.cssSelector("button[ng-click='manager()']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    /** Opens the landing page. The public host is sometimes slow, so one reload is attempted if it does not render in time. */
    public LoginPage open() {
        driver.get(ConfigReader.baseUrl() + "/#/login");
        try {
            waitForVisible(CUSTOMER_LOGIN);
        } catch (TimeoutException first) {
            log.warn("Landing page did not render in time, reloading once");
            driver.navigate().refresh();
            waitForVisible(CUSTOMER_LOGIN);
        }
        return this;
    }

    public CustomerLoginPage customerLogin() {
        click(CUSTOMER_LOGIN);
        return new CustomerLoginPage(driver).waitForLoad();
    }

    public ManagerPage managerLogin() {
        click(MANAGER_LOGIN);
        return new ManagerPage(driver).waitForLoad();
    }
}
