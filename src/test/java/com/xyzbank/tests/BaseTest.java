package com.xyzbank.tests;

import com.xyzbank.driver.DriverFactory;
import com.xyzbank.pages.AccountPage;
import com.xyzbank.pages.LoginPage;
import com.xyzbank.pages.ManagerPage;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Every test method gets a brand-new browser. The bank keeps all of its data in localStorage,
 * so a fresh browser profile means the seed customers and zero balances every time.
 */
public abstract class BaseTest {

    protected static final String SEED_CUSTOMER = "Harry Potter";
    protected static final String SEED_ACCOUNT = "1004";

    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DriverFactory.initDriver();
        driver = DriverFactory.getDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quitDriver();
    }

    protected LoginPage openBank() {
        return new LoginPage(driver).open();
    }

    protected AccountPage loginAsSeedCustomer() {
        return openBank().customerLogin().loginAs(SEED_CUSTOMER);
    }

    protected ManagerPage loginAsManager() {
        return openBank().managerLogin();
    }
}
