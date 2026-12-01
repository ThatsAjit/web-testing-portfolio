package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Dashboard (/web/index.php/dashboard/index), the landing page after login. */
public class DashboardPage extends AppPage {

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    public DashboardPage waitForLoad() {
        wait.until(ExpectedConditions.urlContains("/dashboard"));
        waitForVisible(By.cssSelector(".oxd-topbar-header-breadcrumb h6"));
        return this;
    }
}
