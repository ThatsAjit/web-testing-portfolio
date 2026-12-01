package com.orangehrm.pages;

import com.orangehrm.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;

/** OrangeHRM login page (/web/index.php/auth/login). The demo account is printed on the page itself. */
public class LoginPage extends BasePage {

    private static final By USERNAME = By.cssSelector("input[name='username']");
    private static final By PASSWORD = By.cssSelector("input[name='password']");
    private static final By LOGIN = By.cssSelector("button[type='submit']");
    private static final By ERROR = By.cssSelector(".oxd-alert-content-text");
    private static final By HINTS = By.cssSelector(".orangehrm-demo-credentials p, .orangehrm-login-form p");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        driver.get(ConfigReader.baseUrl() + "/web/index.php/auth/login");
        return waitForLoad();
    }

    public LoginPage waitForLoad() {
        waitForVisible(USERNAME);
        return this;
    }

    public boolean isDisplayed() {
        return !driver.findElements(USERNAME).isEmpty() && driver.findElement(USERNAME).isDisplayed();
    }

    public List<String> hints() {
        return driver.findElements(HINTS).stream().map(e -> e.getText().trim()).filter(t -> !t.isEmpty()).toList();
    }

    /** Submits the form; the caller decides whether to expect the dashboard or an error. */
    public void login(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        click(LOGIN);
    }

    public DashboardPage loginExpectingSuccess(String username, String password) {
        login(username, password);
        return new DashboardPage(driver).waitForLoad();
    }

    public String errorMessage() {
        return text(ERROR);
    }
}
