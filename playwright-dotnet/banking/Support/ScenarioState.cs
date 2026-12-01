using Microsoft.Playwright;
using XyzBankTests.Pages;

namespace XyzBankTests.Support;

/// <summary>
/// State shared between step classes within one scenario. Reqnroll's context injection creates
/// a fresh instance per scenario and passes it to every binding class that takes it in its constructor.
/// </summary>
public class ScenarioState
{
    public IPage Page { get; set; } = null!;
    public LoginPage? Login { get; set; }
    public CustomerLoginPage? CustomerLogin { get; set; }
    public AccountPage? Account { get; set; }
    public TransactionsPage? Transactions { get; set; }
    public ManagerPage? Manager { get; set; }
    public CustomersPage? Customers { get; set; }

    /// <summary>Messages from every JS alert raised during the scenario, most recent last.</summary>
    public List<string> Alerts { get; } = new();

    public string? LastAlert { get; set; }
    public string? LastMessage { get; set; }

    public LoginPage RequireLogin() => Login ?? throw new InvalidOperationException("The bank has not been opened in this scenario.");
    public CustomerLoginPage RequireCustomerLogin() => CustomerLogin ?? throw new InvalidOperationException("The customer login page is not open.");
    public AccountPage RequireAccount() => Account ?? throw new InvalidOperationException("No customer is logged in.");
    public TransactionsPage RequireTransactions() => Transactions ?? throw new InvalidOperationException("The transactions list is not open.");
    public ManagerPage RequireManager() => Manager ?? throw new InvalidOperationException("The bank manager is not logged in.");
    public CustomersPage RequireCustomers() => Customers ?? throw new InvalidOperationException("The customers list is not open.");

    /// <summary>
    /// Runs an action that is expected to raise a JS alert and returns the alert text.
    /// The baseline is taken before the action, so an alert raised synchronously by the click is not missed.
    /// </summary>
    public async Task<string> ExpectAlertAsync(Func<Task> action, int timeoutMs = 10000)
    {
        var count = Alerts.Count;
        await action();
        var deadline = DateTime.UtcNow.AddMilliseconds(timeoutMs);
        while (Alerts.Count == count && DateTime.UtcNow < deadline)
        {
            await Task.Delay(100);
        }
        if (Alerts.Count == count)
        {
            throw new TimeoutException($"No alert appeared within {timeoutMs} ms");
        }
        LastAlert = Alerts[^1];
        return LastAlert;
    }
}
