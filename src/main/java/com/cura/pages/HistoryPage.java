package com.cura.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** History page (history.php#history): one panel per booked appointment in the current session. */
public class HistoryPage extends BasePage {

    private static final By TITLE = By.xpath("//h2[normalize-space()='History']");
    private static final By PANELS = By.cssSelector("#history .panel");
    private static final By EMPTY = By.xpath("//*[@id='history']//p[contains(normalize-space(),'No appointment')]");

    public HistoryPage(WebDriver driver) {
        super(driver);
    }

    public HistoryPage waitForLoad() {
        waitForVisible(TITLE);
        return this;
    }

    public boolean isEmpty() {
        return !driver.findElements(EMPTY).isEmpty();
    }

    public int count() {
        return driver.findElements(PANELS).size();
    }

    /** Keys: visit date, facility, readmission, program, comment. */
    public List<Map<String, String>> appointments() {
        return driver.findElements(PANELS).stream().map(this::toMap).toList();
    }

    private Map<String, String> toMap(WebElement panel) {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("visit date", panel.findElement(By.cssSelector(".panel-heading")).getText().trim());
        m.put("facility", panel.findElement(By.cssSelector("#facility")).getText().trim());
        m.put("readmission", panel.findElement(By.cssSelector("#hospital_readmission")).getText().trim());
        m.put("program", panel.findElement(By.cssSelector("#program")).getText().trim());
        m.put("comment", panel.findElement(By.cssSelector("#comment")).getText().trim());
        return m;
    }
}
