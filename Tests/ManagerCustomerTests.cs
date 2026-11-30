using XyzBankTests.Support;

namespace XyzBankTests.Tests;

public class ManagerCustomerTests : BaseTest
{
    [Test(Description = "Adding a customer shows a success alert with the new id")]
    public async Task AddCustomerShowsSuccessAlert()
    {
        var manager = await LoginAsManagerAsync();

        var alert = await ExpectAlertAsync(() => manager.AddCustomerAsync("Test", "User", "E12345"));

        Assert.That(alert, Is.EqualTo("Customer added successfully with customer id :6"));
    }

    [Test(Description = "Adding an existing customer is rejected as a duplicate")]
    public async Task AddDuplicateCustomerIsRejected()
    {
        var manager = await LoginAsManagerAsync();

        var alert = await ExpectAlertAsync(() => manager.AddCustomerAsync("Harry", "Potter", "E725JB"));

        Assert.That(alert, Is.EqualTo("Please check the details. Customer may be duplicate."));
    }

    [Test(Description = "Opening an account for a customer shows the new account number")]
    public async Task OpenAccountShowsNewAccountNumber()
    {
        var manager = await LoginAsManagerAsync();
        await ExpectAlertAsync(() => manager.AddCustomerAsync("Test", "User", "E12345"));

        var alert = await ExpectAlertAsync(() => manager.OpenAccountAsync("Test User", "Dollar"));

        Assert.That(alert, Is.EqualTo("Account created successfully with account Number :1016"));
    }

    [Test(Description = "Customers list shows the seed customers with their accounts")]
    public async Task CustomersListShowsSeedCustomers()
    {
        var customers = await (await LoginAsManagerAsync()).OpenCustomersAsync();

        var rows = await customers.RowsAsync();
        Assert.Multiple(() =>
        {
            Assert.That(rows, Has.Count.EqualTo(5));
            Assert.That(rows, Has.Some.EqualTo(new[] { "Harry", "Potter", "E725JB", "1004 1005 1006" }));
        });
    }

    [Test(Description = "Search filters the customers list")]
    public async Task SearchFiltersCustomers()
    {
        var customers = await (await LoginAsManagerAsync()).OpenCustomersAsync();

        await customers.SearchAsync("Harry");

        Assert.That(await customers.FullNamesAsync(), Is.EqualTo(new[] { "Harry Potter" }));
    }

    [Test(Description = "Deleting a customer removes the row")]
    public async Task DeleteCustomerRemovesRow()
    {
        var customers = await (await LoginAsManagerAsync()).OpenCustomersAsync();

        await customers.DeleteCustomerAsync("Harry");

        await Assert.MultipleAsync(async () =>
        {
            Assert.That(await customers.Rows.CountAsync(), Is.EqualTo(4));
            Assert.That(await customers.FullNamesAsync(), Does.Not.Contain("Harry Potter"));
        });
    }
}
