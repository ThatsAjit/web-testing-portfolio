using Microsoft.Playwright;
using XyzBankTests.Support;

namespace XyzBankTests.Pages;

/// <summary>Landing page (#/login) with the Customer Login and Bank Manager Login buttons.</summary>
public class LoginPage : BasePage
{
    public LoginPage(IPage page) : base(page)
    {
    }

    private ILocator CustomerLoginButton => Page.Locator("button[ng-click='customer()']");
    private ILocator ManagerLoginButton => Page.Locator("button[ng-click='manager()']");

    /// <summary>Opens the landing page. The public host is sometimes slow, so one reload is attempted if it does not render in time.</summary>
    public async Task<LoginPage> OpenAsync()
    {
        // BaseUrl contains a path, so build the full URL instead of a leading-slash path (which would replace it).
        await Page.GotoAsync(TestConfig.BaseUrl.TrimEnd('/') + "/#/login");
        try
        {
            await CustomerLoginButton.WaitForAsync();
        }
        catch (TimeoutException)
        {
            await Page.ReloadAsync();
            await CustomerLoginButton.WaitForAsync();
        }
        return this;
    }

    public async Task<CustomerLoginPage> CustomerLoginAsync()
    {
        await CustomerLoginButton.ClickAsync();
        return await new CustomerLoginPage(Page).WaitForLoadAsync();
    }

    public async Task<ManagerPage> ManagerLoginAsync()
    {
        await ManagerLoginButton.ClickAsync();
        return await new ManagerPage(Page).WaitForLoadAsync();
    }
}
