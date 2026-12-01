package com.xyzbank.bdd.context;

import com.xyzbank.pages.AccountPage;
import com.xyzbank.pages.CustomerLoginPage;
import com.xyzbank.pages.CustomersPage;
import com.xyzbank.pages.LoginPage;
import com.xyzbank.pages.ManagerPage;
import com.xyzbank.pages.TransactionsPage;
import org.openqa.selenium.WebDriver;

/**
 * State shared between step classes within one scenario. Cucumber's PicoContainer creates a fresh
 * instance per scenario and injects it into every step/hook class that declares it in its constructor.
 */
public class ScenarioContext {

    private WebDriver driver;
    private LoginPage login;
    private CustomerLoginPage customerLogin;
    private AccountPage account;
    private TransactionsPage transactions;
    private ManagerPage manager;
    private CustomersPage customers;
    private String lastAlert;
    private String lastMessage;

    public WebDriver driver() {
        return driver;
    }

    public void setDriver(WebDriver driver) {
        this.driver = driver;
    }

    public LoginPage login() {
        return require(login, "The bank has not been opened in this scenario.");
    }

    public void setLogin(LoginPage login) {
        this.login = login;
    }

    public CustomerLoginPage customerLogin() {
        return require(customerLogin, "The customer login page is not open.");
    }

    public void setCustomerLogin(CustomerLoginPage customerLogin) {
        this.customerLogin = customerLogin;
    }

    public AccountPage account() {
        return require(account, "No customer is logged in.");
    }

    public void setAccount(AccountPage account) {
        this.account = account;
    }

    public TransactionsPage transactions() {
        return require(transactions, "The transactions list is not open.");
    }

    public void setTransactions(TransactionsPage transactions) {
        this.transactions = transactions;
    }

    public ManagerPage manager() {
        return require(manager, "The bank manager is not logged in.");
    }

    public void setManager(ManagerPage manager) {
        this.manager = manager;
    }

    public CustomersPage customers() {
        return require(customers, "The customers list is not open.");
    }

    public void setCustomers(CustomersPage customers) {
        this.customers = customers;
    }

    public String lastAlert() {
        return lastAlert;
    }

    public void setLastAlert(String lastAlert) {
        this.lastAlert = lastAlert;
    }

    public String lastMessage() {
        return lastMessage;
    }

    public void setLastMessage(String lastMessage) {
        this.lastMessage = lastMessage;
    }

    private static <T> T require(T value, String message) {
        if (value == null) {
            throw new IllegalStateException(message);
        }
        return value;
    }
}
