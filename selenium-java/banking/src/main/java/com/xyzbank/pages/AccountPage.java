package com.xyzbank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

/** Customer account page (#/account): balance, account switcher, deposit and withdrawal. */
public class AccountPage extends BasePage {

    private static final By WELCOME_NAME = By.cssSelector("span.fontBig");
    private static final By ACCOUNT_SELECT = By.id("accountSelect");
    private static final By ACCOUNT_NUMBER = By.xpath("//div[@class='center']/strong[1]");
    private static final By BALANCE = By.xpath("//div[@class='center']/strong[2]");
    private static final By CURRENCY = By.xpath("//div[@class='center']/strong[3]");
    private static final By TRANSACTIONS_TAB = By.cssSelector("button[ng-click='transactions()']");
    private static final By DEPOSIT_TAB = By.cssSelector("button[ng-click='deposit()']");
    private static final By WITHDRAW_TAB = By.cssSelector("button[ng-click='withdrawl()']");
    private static final By AMOUNT = By.cssSelector("form input[ng-model='amount']");
    private static final By SUBMIT = By.cssSelector("form button[type='submit']");
    private static final By MESSAGE = By.cssSelector("span.error");
    private static final By LOGOUT = By.cssSelector("button.logout");

    /** Wall-clock second of the last submitted transaction; see waitForNextSecond(). */
    private long lastTransactionSecond = -1;

    public AccountPage(WebDriver driver) {
        super(driver);
    }

    public AccountPage waitForLoad() {
        waitForVisible(WELCOME_NAME);
        waitForVisible(ACCOUNT_NUMBER);
        return this;
    }

    public String welcomeName() {
        return text(WELCOME_NAME);
    }

    public List<String> accountNumbers() {
        return new Select(waitForVisible(ACCOUNT_SELECT)).getOptions().stream().map(o -> o.getText().trim()).toList();
    }

    public AccountPage selectAccount(String accountNumber) {
        new Select(waitForVisible(ACCOUNT_SELECT)).selectByVisibleText(accountNumber);
        waitUntil(d -> accountNumber().equals(accountNumber));
        return this;
    }

    public String accountNumber() {
        return text(ACCOUNT_NUMBER);
    }

    public int balance() {
        return Integer.parseInt(text(BALANCE));
    }

    public String currency() {
        return text(CURRENCY);
    }

    /** Submits a deposit and returns the status message shown under the form. */
    public String deposit(int amount) {
        click(DEPOSIT_TAB);
        return submitAmount("Deposit", amount);
    }

    /** Submits a withdrawal and returns the status message shown under the form. */
    public String withdraw(int amount) {
        click(WITHDRAW_TAB);
        return submitAmount("Withdraw", amount);
    }

    private String submitAmount(String buttonLabel, int amount) {
        // The form is re-rendered when switching tabs; wait for the right submit button.
        waitUntil(ExpectedConditions.textToBePresentInElementLocated(SUBMIT, buttonLabel));
        type(AMOUNT, String.valueOf(amount));
        waitForNextSecond();
        click(SUBMIT);
        lastTransactionSecond = System.currentTimeMillis() / 1000;
        return message();
    }

    /**
     * App quirk: the Transactions page filters by a date range whose input min/max are truncated to whole
     * seconds. If two transactions, or the last transaction and the moment the list is opened, share a
     * wall-clock second, the range input fails validation and the list renders empty. Automation is fast
     * enough to hit that every time, so make sure a new second has started first.
     */
    private void waitForNextSecond() {
        while (System.currentTimeMillis() / 1000 <= lastTransactionSecond) {
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    public String message() {
        return text(MESSAGE);
    }

    public TransactionsPage openTransactions() {
        waitForNextSecond();
        click(TRANSACTIONS_TAB);
        return new TransactionsPage(driver).waitForLoad();
    }

    public CustomerLoginPage logout() {
        click(LOGOUT);
        return new CustomerLoginPage(driver).waitForLoad();
    }
}
