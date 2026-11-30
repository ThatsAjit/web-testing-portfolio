using Microsoft.Playwright;

namespace XyzBankTests.Pages;

/// <summary>Bank Manager area (#/manager): Add Customer, Open Account and Customers tabs.</summary>
public class ManagerPage : BasePage
{
    public ManagerPage(IPage page) : base(page)
    {
    }

    private ILocator AddCustomerTab => Page.Locator("button[ng-click='addCust()']");
    private ILocator OpenAccountTab => Page.Locator("button[ng-click='openAccount()']");
    private ILocator CustomersTab => Page.Locator("button[ng-click='showCust()']");

    private ILocator FirstName => Page.Locator("input[ng-model='fName']");
    private ILocator LastName => Page.Locator("input[ng-model='lName']");
    private ILocator PostCode => Page.Locator("input[ng-model='postCd']");
    private ILocator FormSubmit => Page.Locator("form button[type='submit']");

    private ILocator CustomerSelect => Page.Locator("#userSelect");
    private ILocator CurrencySelect => Page.Locator("#currency");

    public async Task<ManagerPage> WaitForLoadAsync()
    {
        await AddCustomerTab.WaitForAsync();
        return this;
    }

    /// <summary>Fills and submits the Add Customer form. The result alert is captured by BaseTest.</summary>
    public async Task AddCustomerAsync(string firstName, string lastName, string postCode)
    {
        await AddCustomerTab.ClickAsync();
        await FirstName.FillAsync(firstName);
        await LastName.FillAsync(lastName);
        await PostCode.FillAsync(postCode);
        await FormSubmit.ClickAsync();
    }

    /// <summary>Fills and submits the Open Account form. The result alert is captured by BaseTest.</summary>
    public async Task OpenAccountAsync(string customerFullName, string currency)
    {
        await OpenAccountTab.ClickAsync();
        await CustomerSelect.SelectOptionAsync(new SelectOptionValue { Label = customerFullName });
        await CurrencySelect.SelectOptionAsync(new SelectOptionValue { Label = currency });
        await FormSubmit.ClickAsync();
    }

    public async Task<CustomersPage> OpenCustomersAsync()
    {
        await CustomersTab.ClickAsync();
        return await new CustomersPage(Page).WaitForLoadAsync();
    }

    public async Task<LoginPage> HomeAsync()
    {
        await HomeButton.ClickAsync();
        return new LoginPage(Page);
    }
}
