package com.cura.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * The hamburger menu (#menu-toggle) that slides #sidebar-wrapper in from the right with
 * Home, Login or History/Profile/Logout. The slide is a CSS transition, so after the toggle we wait
 * until the panel has fully entered the viewport before reading or clicking its links.
 */
public class SideMenu extends BasePage {

    private static final By TOGGLE = By.id("menu-toggle");
    private static final By WRAPPER = By.id("sidebar-wrapper");
    private static final By LINKS = By.cssSelector("#sidebar-wrapper a:not(#menu-close)");

    public SideMenu(WebDriver driver) {
        super(driver);
    }

    public SideMenu open() {
        jsClick(TOGGLE);
        waitUntil(d -> d.findElement(WRAPPER).getAttribute("class").contains("active"));
        waitUntil(d -> (Boolean) ((JavascriptExecutor) d).executeScript(
                "const r = arguments[0].getBoundingClientRect(); return r.width > 0 && r.left < window.innerWidth - 10;",
                d.findElement(WRAPPER)));
        return this;
    }

    public List<String> links() {
        return driver.findElements(LINKS).stream()
                .map(e -> e.getDomProperty("textContent").trim())
                .filter(t -> !t.isEmpty())
                .toList();
    }

    public void choose(String linkText) {
        WebElement link = driver.findElement(By.xpath("//nav[@id='sidebar-wrapper']//a[normalize-space()='" + linkText + "']"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", link);
    }
}
