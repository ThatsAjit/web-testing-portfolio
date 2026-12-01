package com.cura.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

/** Make Appointment form (#appointment). */
public class AppointmentPage extends BasePage {

    private static final By FACILITY = By.id("combo_facility");
    private static final By READMISSION = By.id("chk_hospotal_readmission");
    private static final By VISIT_DATE = By.id("txt_visit_date");
    private static final By COMMENT = By.id("txt_comment");
    private static final By BOOK = By.id("btn-book-appointment");

    public AppointmentPage(WebDriver driver) {
        super(driver);
    }

    public AppointmentPage waitForLoad() {
        waitForVisible(FACILITY);
        return this;
    }

    public boolean isDisplayed() {
        return !driver.findElements(FACILITY).isEmpty() && driver.findElement(FACILITY).isDisplayed();
    }

    public List<String> facilities() {
        return new Select(waitForVisible(FACILITY)).getOptions().stream().map(o -> o.getText().trim()).toList();
    }

    public AppointmentPage selectFacility(String facility) {
        new Select(waitForVisible(FACILITY)).selectByVisibleText(facility);
        return this;
    }

    public AppointmentPage setReadmission(boolean apply) {
        WebElement box = waitForVisible(READMISSION);
        if (box.isSelected() != apply) {
            jsClick(READMISSION);
        }
        return this;
    }

    /** Medicare, Medicaid or None. */
    public AppointmentPage selectProgram(String program) {
        jsClick(By.id("radio_program_" + program.toLowerCase()));
        return this;
    }

    /**
     * The field has a Bootstrap date picker that re-parses the text on blur and wipes some typed dates.
     * Setting the value without focusing the field keeps the picker closed, so the date survives submit.
     */
    public AppointmentPage setVisitDate(String ddMMyyyy) {
        WebElement input = waitForVisible(VISIT_DATE);
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].value = arguments[1]; arguments[0].dispatchEvent(new Event('change', {bubbles: true}));",
                input, ddMMyyyy);
        return this;
    }

    public AppointmentPage setComment(String comment) {
        jsSetValue(COMMENT, comment);
        return this;
    }

    /** Clicks Book Appointment; with no visit date the browser's required-field check keeps us on the form. */
    public void clickBook() {
        // element.click() on a submit button still runs the browser's required-field validation.
        jsClick(BOOK);
    }

    public ConfirmationPage book() {
        clickBook();
        return new ConfirmationPage(driver).waitForLoad();
    }
}
