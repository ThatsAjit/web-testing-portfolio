using Microsoft.Playwright;
using static Microsoft.Playwright.Assertions;

namespace XyzBankTests.Pages;

/// <summary>Customer account page (#/account): balance, account switcher, deposit and withdrawal.</summary>
public class AccountPage : BasePage
{
    /// <summary>Wall-clock second of the last submitted transaction; see WaitForNextSecondAsync.</summary>
    private long _lastTransactionSecond = -1;

    public AccountPage(IPage page) : base(page)
    {
    }

    public ILocator WelcomeName => Page.Locator("span.fontBig");
    public ILocator AccountSelect => Page.Locator("#accountSelect");
    public ILocator AccountNumber => Page.Locator("div.center > strong").Nth(0);
    public ILocator Balance => Page.Locator("div.center > strong").Nth(1);
    public ILocator Currency => Page.Locator("div.center > strong").Nth(2);
    public ILocator Message => Page.Locator("span.error");

    private ILocator TransactionsTab => Page.Locator("button[ng-click='transactions()']");
    private ILocator DepositTab => Page.Locator("button[ng-click='deposit()']");
    private ILocator WithdrawTab => Page.Locator("button[ng-click='withdrawl()']");
    private ILocator AmountInput => Page.Locator("form input[ng-model='amount']");
    private ILocator SubmitButton => Page.Locator("form button[type='submit']");

    public async Task<AccountPage> WaitForLoadAsync()
    {
        await WelcomeName.WaitForAsync();
        await AccountNumber.WaitForAsync();
        return this;
    }

    public async Task<string> WelcomeNameAsync() => (await WelcomeName.InnerTextAsync()).Trim();

    public async Task<IReadOnlyList<string>> AccountNumbersAsync() =>
        (await AccountSelect.Locator("option").AllInnerTextsAsync()).Select(t => t.Trim()).ToList();

    public async Task<AccountPage> SelectAccountAsync(string accountNumber)
    {
        await AccountSelect.SelectOptionAsync(new SelectOptionValue { Label = accountNumber });
        await Expect(AccountNumber).ToHaveTextAsync(accountNumber, new() { UseInnerText = true, IgnoreCase = false });
        return this;
    }

    public async Task<string> AccountNumberAsync() => (await AccountNumber.InnerTextAsync()).Trim();

    public async Task<int> BalanceAsync() => int.Parse((await Balance.InnerTextAsync()).Trim());

    public async Task<string> CurrencyAsync() => (await Currency.InnerTextAsync()).Trim();

    /// <summary>Submits a deposit and returns the status message shown under the form.</summary>
    public async Task<string> DepositAsync(int amount)
    {
        await DepositTab.ClickAsync();
        return await SubmitAmountAsync("Deposit", amount);
    }

    /// <summary>Submits a withdrawal and returns the status message shown under the form.</summary>
    public async Task<string> WithdrawAsync(int amount)
    {
        await WithdrawTab.ClickAsync();
        return await SubmitAmountAsync("Withdraw", amount);
    }

    private async Task<string> SubmitAmountAsync(string buttonLabel, int amount)
    {
        // The form is re-rendered when switching tabs; wait for the right submit button.
        await Expect(SubmitButton).ToHaveTextAsync(buttonLabel);
        await AmountInput.FillAsync(amount.ToString());
        await WaitForNextSecondAsync();
        await SubmitButton.ClickAsync();
        _lastTransactionSecond = DateTimeOffset.UtcNow.ToUnixTimeSeconds();
        await Expect(Message).ToBeVisibleAsync();
        return await MessageAsync();
    }

    /// <summary>
    /// App quirk: the Transactions page filters by a date range whose input min/max are truncated to whole
    /// seconds. If two transactions, or the last transaction and the moment the list is opened, share a
    /// wall-clock second, the range input fails validation and the list renders empty. Automation is fast
    /// enough to hit that every time, so make sure a new second has started first.
    /// </summary>
    private async Task WaitForNextSecondAsync()
    {
        while (DateTimeOffset.UtcNow.ToUnixTimeSeconds() <= _lastTransactionSecond)
        {
            await Task.Delay(50);
        }
    }

    public async Task<string> MessageAsync() => (await Message.InnerTextAsync()).Trim();

    public async Task<TransactionsPage> OpenTransactionsAsync()
    {
        await WaitForNextSecondAsync();
        await TransactionsTab.ClickAsync();
        return await new TransactionsPage(Page).WaitForLoadAsync();
    }

    public async Task<CustomerLoginPage> LogoutAsync()
    {
        await LogoutButton.ClickAsync();
        return await new CustomerLoginPage(Page).WaitForLoadAsync();
    }
}
