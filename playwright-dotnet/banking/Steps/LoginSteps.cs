using NUnit.Framework;
using Reqnroll;
using XyzBankTests.Pages;
using XyzBankTests.Support;

namespace XyzBankTests.Steps;

[Binding]
public sealed class LoginSteps
{
    private readonly ScenarioState _state;

    public LoginSteps(ScenarioState state)
    {
        _state = state;
    }

    [Given("I open the bank")]
    public async Task GivenIOpenTheBank()
    {
        _state.Login = await new LoginPage(_state.Page).OpenAsync();
    }

    [Given("I choose Customer Login")]
    [When("I choose Customer Login")]
    public async Task WhenIChooseCustomerLogin()
    {
        _state.CustomerLogin = await _state.RequireLogin().CustomerLoginAsync();
    }

    [Given("I am logged in as customer {string}")]
    public async Task GivenIAmLoggedInAsCustomer(string fullName)
    {
        await GivenIOpenTheBank();
        await WhenIChooseCustomerLogin();
        await WhenILogInAsCustomer(fullName);
    }

    [Given("I log in as customer {string}")]
    [When("I log in as customer {string}")]
    public async Task WhenILogInAsCustomer(string fullName)
    {
        if (!_state.Page.Url.EndsWith("#/customer"))
        {
            await WhenIChooseCustomerLogin();
        }
        _state.Account = await _state.RequireCustomerLogin().LoginAsAsync(fullName);
    }

    [Given("I am logged in as the bank manager")]
    public async Task GivenIAmLoggedInAsTheBankManager()
    {
        await GivenIOpenTheBank();
        _state.Manager = await _state.RequireLogin().ManagerLoginAsync();
    }

    [Given("I go to the home page")]
    [When("I go to the home page")]
    public async Task WhenIGoToTheHomePage()
    {
        _state.Login = await _state.RequireManager().HomeAsync();
    }

    [When("I log out")]
    public async Task WhenILogOut()
    {
        _state.CustomerLogin = await _state.RequireAccount().LogoutAsync();
    }

    [Then("the customer dropdown lists:")]
    public async Task ThenTheCustomerDropdownLists(DataTable table)
    {
        // Single-column vertical table: Reqnroll treats the first row as a header, so include it.
        var expected = new List<string> { table.Header.First() };
        expected.AddRange(table.Rows.Select(r => r[0]));
        Assert.That(await _state.RequireCustomerLogin().CustomerNamesAsync(), Is.EqualTo(expected), "Customer names");
    }

    [Then("I am on the customer login page")]
    public async Task ThenIAmOnTheCustomerLoginPage()
    {
        Assert.Multiple(async () =>
        {
            Assert.That(await _state.RequireCustomerLogin().UserSelect.IsVisibleAsync(), Is.True, "Customer dropdown is shown");
            Assert.That(_state.Page.Url, Does.EndWith("#/customer"));
        });
        await Task.CompletedTask;
    }

    [Then("I am on the account page")]
    public void ThenIAmOnTheAccountPage()
    {
        Assert.That(_state.Page.Url, Does.EndWith("#/account"));
    }
}
