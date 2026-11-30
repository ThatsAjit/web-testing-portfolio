package com.xyzbank.tests;

import com.xyzbank.pages.AccountPage;
import com.xyzbank.pages.ManagerPage;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.assertEquals;

public class EndToEndTests extends BaseTest {

    @Test(description = "A customer created by the manager can log in, deposit and see the transaction")
    public void newCustomerCanTransactAfterAccountIsOpened() {
        ManagerPage manager = loginAsManager();
        manager.addCustomer("Jane", "Doe", "SW1A1AA");
        manager.openAccount("Jane Doe", "Rupee");

        AccountPage account = manager.home().customerLogin().loginAs("Jane Doe");

        assertEquals(account.welcomeName(), "Jane Doe");
        assertEquals(account.accountNumber(), "1016");
        assertEquals(account.currency(), "Rupee");
        assertEquals(account.balance(), 0);

        account.deposit(1000);
        assertEquals(account.balance(), 1000);

        List<List<String>> rows = account.openTransactions().waitForRows(1).rows();
        assertEquals(rows.get(0).subList(1, 3), List.of("1000", "Credit"));
    }
}
