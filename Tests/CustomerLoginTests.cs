using XyzBankTests.Support;

namespace XyzBankTests.Tests;

public class CustomerLoginTests : BaseTest
{
    [Test(Description = "Customer dropdown lists the five seed customers")]
    public async Task CustomerDropdownListsSeedCustomers()
    {
        var login = await (await OpenBankAsync()).CustomerLoginAsync();

        Assert.That(await login.CustomerNamesAsync(), Is.EqualTo(new[]
        {
            "Hermoine Granger", "Harry Potter", "Ron Weasly", "Albus Dumbledore", "Neville Longbottom",
        }));
    }

    [Test(Description = "Logging in shows the welcome name, first account, zero balance and currency")]
    public async Task CustomerLoginShowsAccountSummary()
    {
        var account = await LoginAsSeedCustomerAsync();

        await Assert.MultipleAsync(async () =>
        {
            Assert.That(await account.WelcomeNameAsync(), Is.EqualTo(SeedCustomer));
            Assert.That(await account.AccountNumberAsync(), Is.EqualTo(SeedAccount));
            Assert.That(await account.BalanceAsync(), Is.Zero);
            Assert.That(await account.CurrencyAsync(), Is.EqualTo("Dollar"));
            Assert.That(account.Url, Does.EndWith("#/account"));
        });
    }

    [Test(Description = "Customer can switch between their accounts")]
    public async Task CustomerCanSwitchAccounts()
    {
        var account = await LoginAsSeedCustomerAsync();

        Assert.That(await account.AccountNumbersAsync(), Is.EqualTo(new[] { "1004", "1005", "1006" }));
        await account.SelectAccountAsync("1005");
        await Assert.MultipleAsync(async () =>
        {
            Assert.That(await account.AccountNumberAsync(), Is.EqualTo("1005"));
            Assert.That(await account.CurrencyAsync(), Is.EqualTo("Pound"));
        });
    }

    [Test(Description = "Logout returns to the customer login page")]
    public async Task LogoutReturnsToCustomerLogin()
    {
        var account = await LoginAsSeedCustomerAsync();

        var login = await account.LogoutAsync();

        await Assert.MultipleAsync(async () =>
        {
            Assert.That(await login.UserSelect.IsVisibleAsync(), Is.True, "Customer dropdown is shown again");
            Assert.That(login.Url, Does.EndWith("#/customer"));
        });
    }
}
