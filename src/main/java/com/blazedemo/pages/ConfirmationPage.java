package com.blazedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Confirmation page (confirmation.php): a title and a two-column table of booking details. */
public class ConfirmationPage extends BasePage {

    private static final By TITLE = By.tagName("h1");
    private static final By ROWS = By.cssSelector("table tr");

    public ConfirmationPage(WebDriver driver) {
        super(driver);
    }

    public ConfirmationPage waitForLoad() {
        waitForVisible(TITLE);
        waitForAll(ROWS);
        return this;
    }

    public String title() {
        return text(TITLE);
    }

    /** "Id" -> "1796035667415", "Status" -> "PendingCapture", "Amount" -> "555 USD", ... */
    public Map<String, String> details() {
        Map<String, String> m = new LinkedHashMap<>();
        for (WebElement row : driver.findElements(ROWS)) {
            List<WebElement> cells = row.findElements(By.tagName("td"));
            if (cells.size() >= 2) {
                m.put(cells.get(0).getText().trim(), cells.get(1).getText().trim());
            }
        }
        return m;
    }
}
