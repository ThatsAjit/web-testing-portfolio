package com.xyzbank.tests;

import com.xyzbank.pages.AccountPage;
import com.xyzbank.pages.CustomerLoginPage;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class CustomerLoginTests extends BaseTest {

    @Test(description = "Customer dropdown lists the five seed customers")
    public void customerDropdownListsSeedCustomers() {
        CustomerLoginPage login = openBank().customerLogin();

        assertEquals(login.customerNames(), List.of(
                "Hermoine Granger", "Harry Potter", "Ron Weasly", "Albus Dumbledore", "Neville Longbottom"));
    }

    @Test(description = "Logging in shows the welcome name, first account, zero balance and currency")
    public void customerLoginShowsAccountSummary() {
        AccountPage account = loginAsSeedCustomer();

        assertEquals(account.welcomeName(), SEED_CUSTOMER);
        assertEquals(account.accountNumber(), SEED_ACCOUNT);
        assertEquals(account.balance(), 0);
        assertEquals(account.currency(), "Dollar");
        assertTrue(account.currentUrl().endsWith("#/account"), account.currentUrl());
    }

    @Test(description = "Customer can switch between their accounts")
    public void customerCanSwitchAccounts() {
        AccountPage account = loginAsSeedCustomer();

        assertEquals(account.accountNumbers(), List.of("1004", "1005", "1006"));
        account.selectAccount("1005");
        assertEquals(account.accountNumber(), "1005");
        assertEquals(account.currency(), "Pound");
    }

    @Test(description = "Logout returns to the customer login page")
    public void logoutReturnsToCustomerLogin() {
        CustomerLoginPage login = loginAsSeedCustomer().logout();

        assertTrue(login.isDisplayed(), "Customer dropdown is shown again");
        assertTrue(login.currentUrl().endsWith("#/customer"), login.currentUrl());
    }
}
