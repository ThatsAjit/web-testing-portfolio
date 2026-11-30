using NUnit.Framework;
using Reqnroll;
using XyzBankTests.Support;

namespace XyzBankTests.Steps;

[Binding]
public sealed class ManagerSteps
{
    private readonly ScenarioState _state;

    public ManagerSteps(ScenarioState state)
    {
        _state = state;
    }

    [Given("I add a customer {string} {string} with post code {string}")]
    [When("I add a customer {string} {string} with post code {string}")]
    public async Task WhenIAddACustomer(string firstName, string lastName, string postCode)
    {
        await _state.ExpectAlertAsync(() => _state.RequireManager().AddCustomerAsync(firstName, lastName, postCode));
    }

    [Given("I open a {string} account for {string}")]
    [When("I open a {string} account for {string}")]
    public async Task WhenIOpenAnAccountFor(string currency, string customerFullName)
    {
        await _state.ExpectAlertAsync(() => _state.RequireManager().OpenAccountAsync(customerFullName, currency));
    }

    [Given("I open the customers list")]
    [When("I open the customers list")]
    public async Task WhenIOpenTheCustomersList()
    {
        _state.Customers = await _state.RequireManager().OpenCustomersAsync();
    }

    [When("I search customers for {string}")]
    public async Task WhenISearchCustomersFor(string text)
    {
        await _state.RequireCustomers().SearchAsync(text);
    }

    [When("I delete the customer {string}")]
    public async Task WhenIDeleteTheCustomer(string firstName)
    {
        await _state.RequireCustomers().DeleteCustomerAsync(firstName);
    }

    [Then("I see the alert {string}")]
    public void ThenISeeTheAlert(string expected)
    {
        Assert.That(_state.LastAlert, Is.EqualTo(expected), "Alert text");
    }

    [Then("the customers list has {int} rows")]
    public async Task ThenTheCustomersListHasRows(int count)
    {
        Assert.That(await _state.RequireCustomers().Rows.CountAsync(), Is.EqualTo(count), "Customer rows");
    }

    [Then("the customers list includes:")]
    public async Task ThenTheCustomersListIncludes(DataTable table)
    {
        // Vertical data rows without a header: Reqnroll treats the first row as a header, so include it.
        var expectedRows = new List<string[]> { table.Header.ToArray() };
        expectedRows.AddRange(table.Rows.Select(r => r.Values.ToArray()));
        var rows = await _state.RequireCustomers().RowsAsync();
        foreach (var expected in expectedRows)
        {
            Assert.That(rows, Has.Some.EqualTo(expected), $"Expected row [{string.Join(", ", expected)}]");
        }
    }

    [Then("the customers list shows only {string}")]
    public async Task ThenTheCustomersListShowsOnly(string fullName)
    {
        Assert.That(await _state.RequireCustomers().FullNamesAsync(), Is.EqualTo(new[] { fullName }), "Customer names");
    }

    [Then("the customers list does not include {string}")]
    public async Task ThenTheCustomersListDoesNotInclude(string fullName)
    {
        Assert.That(await _state.RequireCustomers().FullNamesAsync(), Does.Not.Contain(fullName));
    }
}
