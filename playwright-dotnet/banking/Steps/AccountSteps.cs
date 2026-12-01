using NUnit.Framework;
using Reqnroll;
using XyzBankTests.Support;

namespace XyzBankTests.Steps;

[Binding]
public sealed class AccountSteps
{
    private readonly ScenarioState _state;

    public AccountSteps(ScenarioState state)
    {
        _state = state;
    }

    [Given("I deposit {int}")]
    [When("I deposit {int}")]
    public async Task WhenIDeposit(int amount)
    {
        _state.LastMessage = await _state.RequireAccount().DepositAsync(amount);
    }

    [Given("I withdraw {int}")]
    [When("I withdraw {int}")]
    public async Task WhenIWithdraw(int amount)
    {
        _state.LastMessage = await _state.RequireAccount().WithdrawAsync(amount);
    }

    [When("I switch to account {string}")]
    public async Task WhenISwitchToAccount(string accountNumber)
    {
        await _state.RequireAccount().SelectAccountAsync(accountNumber);
    }

    [Given("I open the transactions list")]
    [When("I open the transactions list")]
    public async Task WhenIOpenTheTransactionsList()
    {
        _state.Transactions = await _state.RequireAccount().OpenTransactionsAsync();
    }

    [When("I reset the transactions")]
    public async Task WhenIResetTheTransactions()
    {
        await _state.RequireTransactions().ResetAsync();
    }

    [Then("I see the welcome name {string}")]
    public async Task ThenISeeTheWelcomeName(string name)
    {
        Assert.That(await _state.RequireAccount().WelcomeNameAsync(), Is.EqualTo(name), "Welcome name");
    }

    [Then("the account number is {string}")]
    public async Task ThenTheAccountNumberIs(string accountNumber)
    {
        Assert.That(await _state.RequireAccount().AccountNumberAsync(), Is.EqualTo(accountNumber), "Account number");
    }

    [Then("the balance is {int}")]
    public async Task ThenTheBalanceIs(int balance)
    {
        Assert.That(await _state.RequireAccount().BalanceAsync(), Is.EqualTo(balance), "Balance");
    }

    [Then("the currency is {string}")]
    public async Task ThenTheCurrencyIs(string currency)
    {
        Assert.That(await _state.RequireAccount().CurrencyAsync(), Is.EqualTo(currency), "Currency");
    }

    [Then("my accounts are {string}")]
    public async Task ThenMyAccountsAre(string commaSeparated)
    {
        var expected = commaSeparated.Split(',').Select(s => s.Trim()).ToList();
        Assert.That(await _state.RequireAccount().AccountNumbersAsync(), Is.EqualTo(expected), "Account numbers");
    }

    [Then("I see the message {string}")]
    public void ThenISeeTheMessage(string message)
    {
        Assert.That(_state.LastMessage, Is.EqualTo(message), "Status message");
    }

    [Given("the transactions list has {int} rows")]
    [Then("the transactions list has {int} rows")]
    public async Task ThenTheTransactionsListHasRows(int count)
    {
        await _state.RequireTransactions().WaitForRowsAsync(count);
        Assert.That(await _state.RequireTransactions().Rows.CountAsync(), Is.EqualTo(count), "Transaction rows");
    }

    [Then("the transactions list is empty")]
    public async Task ThenTheTransactionsListIsEmpty()
    {
        Assert.That(await _state.RequireTransactions().Rows.CountAsync(), Is.Zero, "Transaction rows");
    }

    [Then("transaction {int} is a {string} of {int}")]
    public async Task ThenTransactionIsAOf(int index, string type, int amount)
    {
        var row = (await _state.RequireTransactions().RowsAsync())[index - 1];
        Assert.That(row.Skip(1), Is.EqualTo(new[] { amount.ToString(), type }), $"Transaction {index}");
    }
}
