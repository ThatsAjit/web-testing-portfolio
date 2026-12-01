package com.xyzbank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/** Customers list (#/manager/list) with search and delete. */
public class CustomersPage extends BasePage {

    private static final By SEARCH = By.cssSelector("input[ng-model='searchCustomer']");
    private static final By ROWS = By.cssSelector("table tbody tr");

    public CustomersPage(WebDriver driver) {
        super(driver);
    }

    public CustomersPage waitForLoad() {
        waitForVisible(SEARCH);
        waitForAll(ROWS);
        return this;
    }

    public CustomersPage search(String text) {
        type(SEARCH, text);
        return this;
    }

    /** Each row as [first name, last name, post code, account numbers]. */
    public List<List<String>> rows() {
        return driver.findElements(ROWS).stream()
                .map(r -> r.findElements(By.tagName("td")).stream().limit(4).map(WebElement::getText).map(String::trim).toList())
                .toList();
    }

    public int rowCount() {
        return driver.findElements(ROWS).size();
    }

    public List<String> fullNames() {
        return rows().stream().map(r -> r.get(0) + " " + r.get(1)).toList();
    }

    public CustomersPage deleteCustomer(String firstName) {
        int before = rowCount();
        click(By.xpath("//tbody/tr[td[1][normalize-space()='" + firstName + "']]//button[normalize-space()='Delete']"));
        waitUntil(d -> d.findElements(ROWS).size() == before - 1);
        return this;
    }
}
