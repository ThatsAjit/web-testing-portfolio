package com.xyzbank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.util.List;

/** Transaction history (#/listTx). Rows are rendered shortly after the page opens. */
public class TransactionsPage extends BasePage {

    private static final By BACK = By.cssSelector("button[ng-click='back()']");
    private static final By RESET = By.cssSelector("button[ng-click='reset()']");
    private static final By ROWS = By.cssSelector("table tbody tr");

    public TransactionsPage(WebDriver driver) {
        super(driver);
    }

    public TransactionsPage waitForLoad() {
        waitForVisible(BACK);
        return this;
    }

    public TransactionsPage waitForRows(int expectedCount) {
        waitUntil(d -> d.findElements(ROWS).size() == expectedCount);
        return this;
    }

    /** Each row as [date-time, amount, type]. */
    public List<List<String>> rows() {
        return driver.findElements(ROWS).stream()
                .map(r -> r.findElements(By.tagName("td")).stream().map(WebElement::getText).map(String::trim).toList())
                .toList();
    }

    public int rowCount() {
        return driver.findElements(ROWS).size();
    }

    public TransactionsPage reset() {
        click(RESET);
        waitUntil(d -> d.findElements(ROWS).isEmpty());
        return this;
    }

    public AccountPage back() {
        click(BACK);
        return new AccountPage(driver).waitForLoad();
    }
}
