package com.xyzbank.tests;

import com.xyzbank.pages.CustomersPage;
import com.xyzbank.pages.ManagerPage;
import org.testng.annotations.Test;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class ManagerCustomerTests extends BaseTest {

    @Test(description = "Adding a customer shows a success alert with the new id")
    public void addCustomerShowsSuccessAlert() {
        String alert = loginAsManager().addCustomer("Test", "User", "E12345");

        assertEquals(alert, "Customer added successfully with customer id :6");
    }

    @Test(description = "Adding an existing customer is rejected as a duplicate")
    public void addDuplicateCustomerIsRejected() {
        String alert = loginAsManager().addCustomer("Harry", "Potter", "E725JB");

        assertEquals(alert, "Please check the details. Customer may be duplicate.");
    }

    @Test(description = "Opening an account for a customer shows the new account number")
    public void openAccountShowsNewAccountNumber() {
        ManagerPage manager = loginAsManager();
        manager.addCustomer("Test", "User", "E12345");

        String alert = manager.openAccount("Test User", "Dollar");

        assertEquals(alert, "Account created successfully with account Number :1016");
    }

    @Test(description = "Customers list shows the seed customers with their accounts")
    public void customersListShowsSeedCustomers() {
        CustomersPage customers = loginAsManager().openCustomers();

        assertEquals(customers.rowCount(), 5);
        assertTrue(customers.rows().contains(List.of("Harry", "Potter", "E725JB", "1004 1005 1006")), customers.rows().toString());
    }

    @Test(description = "Search filters the customers list")
    public void searchFiltersCustomers() {
        CustomersPage customers = loginAsManager().openCustomers().search("Harry");

        assertEquals(customers.fullNames(), List.of("Harry Potter"));
    }

    @Test(description = "Deleting a customer removes the row")
    public void deleteCustomerRemovesRow() {
        CustomersPage customers = loginAsManager().openCustomers().deleteCustomer("Harry");

        assertEquals(customers.rowCount(), 4);
        assertFalse(customers.fullNames().contains("Harry Potter"), customers.fullNames().toString());
    }
}
