package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/** PIM > Add Employee (/web/index.php/pim/addEmployee). */
public class AddEmployeePage extends AppPage {

    private static final By FIRST_NAME = By.cssSelector("input[name='firstName']");
    private static final By LAST_NAME = By.cssSelector("input[name='lastName']");
    private static final By SAVE = By.cssSelector("button[type='submit']");
    private static final By ERRORS = By.cssSelector(".oxd-input-field-error-message");

    public AddEmployeePage(WebDriver driver) {
        super(driver);
    }

    public AddEmployeePage waitForLoad() {
        waitForVisible(FIRST_NAME);
        waitForSpinnerToGo();
        return this;
    }

    public AddEmployeePage setFirstName(String firstName) {
        type(FIRST_NAME, firstName);
        return this;
    }

    public AddEmployeePage setLastName(String lastName) {
        type(LAST_NAME, lastName);
        return this;
    }

    /** The id field is pre-filled by the app; it is a Vue input, so clear it with the keyboard rather than clear(). */
    public AddEmployeePage setEmployeeId(String employeeId) {
        WebElement input = waitForVisible(inputUnderLabel("Employee Id"));
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
        input.sendKeys(employeeId);
        return this;
    }

    public void clickSave() {
        click(SAVE);
    }

    public PersonalDetailsPage save() {
        clickSave();
        return new PersonalDetailsPage(driver).waitForLoad();
    }

    public List<String> validationErrors() {
        waitUntil(d -> !d.findElements(ERRORS).isEmpty());
        return driver.findElements(ERRORS).stream().map(e -> e.getText().trim()).toList();
    }
}
