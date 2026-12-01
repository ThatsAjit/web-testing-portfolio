package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/** Shared chrome of every signed-in OrangeHRM page: top bar breadcrumb, left main menu, user dropdown. */
public abstract class AppPage extends BasePage {

    private static final By BREADCRUMB = By.cssSelector(".oxd-topbar-header-breadcrumb h6");
    private static final By MENU_ITEMS = By.cssSelector(".oxd-main-menu-item");
    private static final By USER_DROPDOWN = By.cssSelector(".oxd-userdropdown-tab");
    private static final By SPINNER = By.cssSelector(".oxd-loading-spinner");

    protected AppPage(WebDriver driver) {
        super(driver);
    }

    /** First breadcrumb entry, e.g. "Dashboard", "PIM", "Admin". */
    public String breadcrumb() {
        return text(BREADCRUMB);
    }

    public List<String> menuItems() {
        return waitForAll(MENU_ITEMS).stream().map(e -> e.getText().trim()).toList();
    }

    public void openModule(String name) {
        click(By.xpath("//a[contains(@class,'oxd-main-menu-item')][.//span[normalize-space()='" + name + "']]"));
        waitForSpinnerToGo();
    }

    public LoginPage logout() {
        click(USER_DROPDOWN);
        click(By.xpath("//a[@role='menuitem' and normalize-space()='Logout']"));
        return new LoginPage(driver).waitForLoad();
    }

    protected void waitForSpinnerToGo() {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(SPINNER));
    }

    /** OrangeHRM inputs have no ids; find the input under its label text. */
    protected By inputUnderLabel(String label) {
        return By.xpath("//label[normalize-space()='" + label + "']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    }
}
