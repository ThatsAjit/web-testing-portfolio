package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Common behaviour of OrangeHRM list screens (employee list, system users): a filter form with
 * Search/Reset, a "(N) Records Found" summary and a table of rows.
 */
public abstract class RecordListPage extends AppPage {

    private static final By RECORDS = By.cssSelector(".orangehrm-horizontal-padding span.oxd-text");
    private static final By ROWS = By.cssSelector(".oxd-table-body .oxd-table-row");
    private static final By SEARCH = By.xpath("//button[normalize-space()='Search']");
    private static final By TOP_TABS = By.cssSelector(".oxd-topbar-body-nav-tab");

    protected RecordListPage(WebDriver driver) {
        super(driver);
    }

    /** e.g. "(286) Records Found", "(1) Record Found" or "No Records Found". */
    public String recordsText() {
        return text(RECORDS);
    }

    public int recordCount() {
        String t = recordsText();
        if (t.startsWith("No")) {
            return 0;
        }
        return Integer.parseInt(t.replaceAll("[^0-9]", ""));
    }

    public int rowCount() {
        return driver.findElements(ROWS).size();
    }

    /** Cell texts of a row; OrangeHRM prefixes each cell with its column name on narrow layouts, so only the value is kept. */
    public List<String> row(int index) {
        WebElement row = driver.findElements(ROWS).get(index);
        return row.findElements(By.cssSelector(".oxd-table-cell")).stream()
                .map(c -> {
                    String[] lines = c.getText().trim().split("\n");
                    return lines[lines.length - 1].trim();
                })
                .toList();
    }

    public List<String> topTabs() {
        return waitForAll(TOP_TABS).stream().map(e -> e.getText().trim()).toList();
    }

    public void openTab(String name) {
        click(By.xpath("//a[contains(@class,'oxd-topbar-body-nav-tab-item') and normalize-space()='" + name + "']"));
        waitForSpinnerToGo();
    }

    protected void filterAndSearch(String label, String value) {
        String before = recordsText();
        type(inputUnderLabel(label), value);
        click(SEARCH);
        waitForSpinnerToGo();
        waitUntil(d -> !recordsText().equals(before) || recordCount() <= 1);
    }

    public RecordListPage waitForLoad() {
        waitForVisible(RECORDS);
        waitForSpinnerToGo();
        return this;
    }
}
