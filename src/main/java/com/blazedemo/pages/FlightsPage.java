package com.blazedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/** Flight results (reserve.php): one row per flight with a Choose This Flight button. */
public class FlightsPage extends BasePage {

    private static final By HEADING = By.tagName("h3");
    private static final By ROWS = By.cssSelector("table tbody tr");

    public FlightsPage(WebDriver driver) {
        super(driver);
    }

    public FlightsPage waitForLoad() {
        waitForVisible(HEADING);
        waitForAll(ROWS);
        return this;
    }

    public String heading() {
        return text(HEADING);
    }

    public int flightCount() {
        return driver.findElements(ROWS).size();
    }

    /** Each flight as [flight number, airline, departs, arrives, price]; the Choose column is skipped. */
    public List<List<String>> flights() {
        return driver.findElements(ROWS).stream()
                .map(r -> r.findElements(By.tagName("td")).stream().skip(1).map(WebElement::getText).map(String::trim).toList())
                .toList();
    }

    /** 1-based row index. */
    public PurchasePage chooseFlight(int index) {
        click(By.cssSelector("table tbody tr:nth-child(" + index + ") input[type='submit']"));
        return new PurchasePage(driver).waitForLoad();
    }
}
