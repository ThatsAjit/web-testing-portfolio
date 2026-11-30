package com.ecommerce.tests;

import com.ecommerce.driver.DriverFactory;
import com.ecommerce.pages.HomePage;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Every test method gets a brand-new browser, which also means a brand-new (empty) server-side cart,
 * because the store keys the cart on a per-session cookie.
 */
public abstract class BaseTest {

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

    protected HomePage openStore() {
        return new HomePage(driver).open();
    }
}
