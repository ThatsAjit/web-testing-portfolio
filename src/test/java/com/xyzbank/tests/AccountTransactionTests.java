package com.xyzbank.tests;

import com.xyzbank.pages.AccountPage;
import com.xyzbank.pages.TransactionsPage;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.assertEquals;

public class AccountTransactionTests extends BaseTest {

    @Test(description = "Deposit increases the balance and shows a success message")
    public void depositIncreasesBalance() {
        AccountPage account = loginAsSeedCustomer();

        String message = account.deposit(500);

        assertEquals(message, "Deposit Successful");
        assertEquals(account.balance(), 500);
    }

    @Test(description = "Withdrawal within the balance decreases it and shows a success message")
    public void withdrawalDecreasesBalance() {
        AccountPage account = loginAsSeedCustomer();
        account.deposit(500);

        String message = account.withdraw(200);

        assertEquals(message, "Transaction successful");
        assertEquals(account.balance(), 300);
    }

    @Test(description = "Withdrawal above the balance is rejected and the balance is unchanged")
    public void withdrawalOverBalanceIsRejected() {
        AccountPage account = loginAsSeedCustomer();
        account.deposit(100);

        String message = account.withdraw(101);

        assertEquals(message, "Transaction Failed. You can not withdraw amount more than the balance.");
        assertEquals(account.balance(), 100);
    }

    @Test(description = "Transactions list shows a credit and a debit in order")
    public void transactionsListShowsCreditAndDebit() {
        AccountPage account = loginAsSeedCustomer();
        account.deposit(500);
        account.withdraw(200);

        TransactionsPage transactions = account.openTransactions().waitForRows(2);
        List<List<String>> rows = transactions.rows();

        assertEquals(rows.get(0).subList(1, 3), List.of("500", "Credit"));
        assertEquals(rows.get(1).subList(1, 3), List.of("200", "Debit"));
    }

    @Test(description = "Reset clears the transaction history")
    public void resetClearsTransactions() {
        AccountPage account = loginAsSeedCustomer();
        account.deposit(50);

        TransactionsPage transactions = account.openTransactions().waitForRows(1).reset();

        assertEquals(transactions.rowCount(), 0);
    }

    @Test(description = "Deposits are tracked per account")
    public void balancesAreTrackedPerAccount() {
        AccountPage account = loginAsSeedCustomer();
        account.deposit(300);

        account.selectAccount("1005");
        assertEquals(account.balance(), 0, "Second account untouched");

        account.selectAccount("1004");
        assertEquals(account.balance(), 300, "First account keeps its deposit");
    }
}
