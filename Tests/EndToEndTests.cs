using XyzBankTests.Support;

namespace XyzBankTests.Tests;

public class EndToEndTests : BaseTest
{
    [Test(Description = "A customer created by the manager can log in, deposit and see the transaction")]
    public async Task NewCustomerCanTransactAfterAccountIsOpened()
    {
        var manager = await LoginAsManagerAsync();
        await ExpectAlertAsync(() => manager.AddCustomerAsync("Jane", "Doe", "SW1A1AA"));
        await ExpectAlertAsync(() => manager.OpenAccountAsync("Jane Doe", "Rupee"));

        var login = await (await manager.HomeAsync()).CustomerLoginAsync();
        var account = await login.LoginAsAsync("Jane Doe");

        await Assert.MultipleAsync(async () =>
        {
            Assert.That(await account.WelcomeNameAsync(), Is.EqualTo("Jane Doe"));
            Assert.That(await account.AccountNumberAsync(), Is.EqualTo("1016"));
            Assert.That(await account.CurrencyAsync(), Is.EqualTo("Rupee"));
            Assert.That(await account.BalanceAsync(), Is.Zero);
        });

        await account.DepositAsync(1000);
        Assert.That(await account.BalanceAsync(), Is.EqualTo(1000));

        var transactions = await account.OpenTransactionsAsync();
        await transactions.WaitForRowsAsync(1);
        var rows = await transactions.RowsAsync();
        Assert.That(rows[0].Skip(1), Is.EqualTo(new[] { "1000", "Credit" }));
    }
}
