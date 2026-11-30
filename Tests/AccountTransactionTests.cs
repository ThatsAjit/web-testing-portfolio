using XyzBankTests.Support;

namespace XyzBankTests.Tests;

public class AccountTransactionTests : BaseTest
{
    [Test(Description = "Deposit increases the balance and shows a success message")]
    public async Task DepositIncreasesBalance()
    {
        var account = await LoginAsSeedCustomerAsync();

        var message = await account.DepositAsync(500);

        await Assert.MultipleAsync(async () =>
        {
            Assert.That(message, Is.EqualTo("Deposit Successful"));
            Assert.That(await account.BalanceAsync(), Is.EqualTo(500));
        });
    }

    [Test(Description = "Withdrawal within the balance decreases it and shows a success message")]
    public async Task WithdrawalDecreasesBalance()
    {
        var account = await LoginAsSeedCustomerAsync();
        await account.DepositAsync(500);

        var message = await account.WithdrawAsync(200);

        await Assert.MultipleAsync(async () =>
        {
            Assert.That(message, Is.EqualTo("Transaction successful"));
            Assert.That(await account.BalanceAsync(), Is.EqualTo(300));
        });
    }

    [Test(Description = "Withdrawal above the balance is rejected and the balance is unchanged")]
    public async Task WithdrawalOverBalanceIsRejected()
    {
        var account = await LoginAsSeedCustomerAsync();
        await account.DepositAsync(100);

        var message = await account.WithdrawAsync(101);

        await Assert.MultipleAsync(async () =>
        {
            Assert.That(message, Is.EqualTo("Transaction Failed. You can not withdraw amount more than the balance."));
            Assert.That(await account.BalanceAsync(), Is.EqualTo(100));
        });
    }

    [Test(Description = "Transactions list shows a credit and a debit in order")]
    public async Task TransactionsListShowsCreditAndDebit()
    {
        var account = await LoginAsSeedCustomerAsync();
        await account.DepositAsync(500);
        await account.WithdrawAsync(200);

        var transactions = await account.OpenTransactionsAsync();
        await transactions.WaitForRowsAsync(2);
        var rows = await transactions.RowsAsync();

        Assert.Multiple(() =>
        {
            Assert.That(rows[0].Skip(1), Is.EqualTo(new[] { "500", "Credit" }));
            Assert.That(rows[1].Skip(1), Is.EqualTo(new[] { "200", "Debit" }));
        });
    }

    [Test(Description = "Reset clears the transaction history")]
    public async Task ResetClearsTransactions()
    {
        var account = await LoginAsSeedCustomerAsync();
        await account.DepositAsync(50);

        var transactions = await account.OpenTransactionsAsync();
        await transactions.WaitForRowsAsync(1);
        await transactions.ResetAsync();

        Assert.That(await transactions.Rows.CountAsync(), Is.Zero);
    }

    [Test(Description = "Deposits are tracked per account")]
    public async Task BalancesAreTrackedPerAccount()
    {
        var account = await LoginAsSeedCustomerAsync();
        await account.DepositAsync(300);

        await account.SelectAccountAsync("1005");
        Assert.That(await account.BalanceAsync(), Is.Zero, "Second account untouched");

        await account.SelectAccountAsync("1004");
        Assert.That(await account.BalanceAsync(), Is.EqualTo(300), "First account keeps its deposit");
    }
}
