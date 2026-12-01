package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** PIM > employee > Personal Details (/web/index.php/pim/viewPersonalDetails/empNumber/N), shown after Save. */
public class PersonalDetailsPage extends AppPage {

    private static final By TITLE = By.xpath("//h6[normalize-space()='Personal Details']");
    private static final By EMPLOYEE_NAME = By.cssSelector(".orangehrm-edit-employee-name h6");
    private static final By FIRST_NAME = By.cssSelector("input[name='firstName']");
    private static final By LAST_NAME = By.cssSelector("input[name='lastName']");

    public PersonalDetailsPage(WebDriver driver) {
        super(driver);
    }

    public PersonalDetailsPage waitForLoad() {
        wait.until(ExpectedConditions.urlContains("/viewPersonalDetails/"));
        waitForVisible(TITLE);
        waitForSpinnerToGo();
        waitUntil(d -> !d.findElement(FIRST_NAME).getAttribute("value").isBlank());
        return this;
    }

    public String title() {
        return text(TITLE);
    }

    public String employeeName() {
        return text(EMPLOYEE_NAME);
    }

    public String firstName() {
        return driver.findElement(FIRST_NAME).getAttribute("value").trim();
    }

    public String lastName() {
        return driver.findElement(LAST_NAME).getAttribute("value").trim();
    }
}
