using Microsoft.Playwright;

namespace XyzBankTests.Pages;

/// <summary>Customer login (#/customer): pick a name from the dropdown and press Login.</summary>
public class CustomerLoginPage : BasePage
{
    public CustomerLoginPage(IPage page) : base(page)
    {
    }

    public ILocator UserSelect => Page.Locator("#userSelect");
    private ILocator LoginButton => Page.Locator("button[type='submit']");

    public async Task<CustomerLoginPage> WaitForLoadAsync()
    {
        await UserSelect.WaitForAsync();
        return this;
    }

    public async Task<IReadOnlyList<string>> CustomerNamesAsync() =>
        (await UserSelect.Locator("option").AllInnerTextsAsync())
            .Select(t => t.Trim())
            .Where(t => !t.StartsWith("---"))
            .ToList();

    public async Task<CustomerLoginPage> SelectCustomerAsync(string fullName)
    {
        await UserSelect.SelectOptionAsync(new SelectOptionValue { Label = fullName });
        return this;
    }

    public async Task<AccountPage> LoginAsync()
    {
        await LoginButton.ClickAsync();
        return await new AccountPage(Page).WaitForLoadAsync();
    }

    public async Task<AccountPage> LoginAsAsync(string fullName)
    {
        await SelectCustomerAsync(fullName);
        return await LoginAsync();
    }
}
