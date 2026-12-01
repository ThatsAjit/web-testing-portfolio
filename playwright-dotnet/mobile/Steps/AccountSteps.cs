using MobileStoreTests.Pages;
using MobileStoreTests.Support;
using NUnit.Framework;
using Reqnroll;

namespace MobileStoreTests.Steps;

[Binding]
public sealed class AccountSteps
{
    private readonly ScenarioState _state;

    public AccountSteps(ScenarioState state)
    {
        _state = state;
    }

    [When("I register a new account with a unique e-mail")]
    public async Task WhenIRegisterANewAccountWithAUniqueEmail()
    {
        var email = $"bdd.{DateTimeOffset.UtcNow.ToUnixTimeMilliseconds()}@example.com";
        var password = "Secret123!";
        var account = await new AccountPages(_state.Page).OpenRegisterAsync();
        await account.RegisterAsync("Bdd", "Tester", email, "0123456789", password);
        _state.Account = account;
        _state.RegisteredEmail = email;
        _state.RegisteredPassword = password;
    }

    [When("I open the registration page")]
    public async Task WhenIOpenTheRegistrationPage()
    {
        _state.Account = await new AccountPages(_state.Page).OpenRegisterAsync();
    }

    [When("I submit the registration form empty")]
    public Task WhenISubmitTheRegistrationFormEmpty() => _state.RequireAccount().SubmitAsync();

    [When("I log out")]
    public async Task WhenILogOut()
    {
        _state.Account = await new AccountPages(_state.Page).LogoutAsync();
    }

    [When("I log in with the new account")]
    public async Task WhenILogInWithTheNewAccount()
    {
        var account = await new AccountPages(_state.Page).OpenLoginAsync();
        await account.LoginAsync(_state.RegisteredEmail!, _state.RegisteredPassword!);
        _state.Account = account;
    }

    [Then("I see the page heading {string}")]
    public async Task ThenISeeThePageHeading(string heading)
    {
        Assert.That(await _state.RequirePage().PageHeadingAsync(), Is.EqualTo(heading), "Page heading");
    }

    [Then("I see the warning {string}")]
    public async Task ThenISeeTheWarning(string warning)
    {
        Assert.That(await _state.RequirePage().WarningMessageAsync(), Is.EqualTo(warning), "Warning");
    }

    [Then("the registration form shows the errors:")]
    public async Task ThenTheRegistrationFormShowsTheErrors(DataTable table)
    {
        var errors = await _state.RequireAccount().FieldErrorsAsync();
        foreach (var e in ScenarioState.Column(table))
        {
            Assert.That(errors, Does.Contain(e));
        }
    }
}
