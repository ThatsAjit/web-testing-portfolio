using Microsoft.Playwright;
using MobileStoreTests.Support;

namespace MobileStoreTests.Pages;

/// <summary>Register, login and logout pages (route=account/...).</summary>
public class AccountPages : StorePage
{
    public AccountPages(IPage page) : base(page)
    {
    }

    private ILocator FirstName => Page.Locator("#input-firstname");
    private ILocator LastName => Page.Locator("#input-lastname");
    private ILocator Email => Page.Locator("#input-email");
    private ILocator Telephone => Page.Locator("#input-telephone");
    private ILocator Password => Page.Locator("#input-password");
    private ILocator Confirm => Page.Locator("#input-confirm");
    private ILocator Agree => Page.Locator("input[name='agree']");
    private ILocator Submit => Page.Locator("#content form input[type='submit']");
    public ILocator FieldErrors => Page.Locator("#content .text-danger");

    public async Task<AccountPages> OpenRegisterAsync()
    {
        await Page.GotoAsync(TestConfig.BaseUrl.TrimEnd('/') + "/index.php?route=account/register");
        await FirstName.WaitForAsync();
        return this;
    }

    public async Task<AccountPages> OpenLoginAsync()
    {
        await Page.GotoAsync(TestConfig.BaseUrl.TrimEnd('/') + "/index.php?route=account/login");
        await Email.WaitForAsync();
        return this;
    }

    public async Task<AccountPages> LogoutAsync()
    {
        await Page.GotoAsync(TestConfig.BaseUrl.TrimEnd('/') + "/index.php?route=account/logout");
        await Page.Locator("#content h1").WaitForAsync();
        return this;
    }

    public async Task<AccountPages> RegisterAsync(string firstName, string lastName, string email, string telephone, string password)
    {
        await FirstName.FillAsync(firstName);
        await LastName.FillAsync(lastName);
        await Email.FillAsync(email);
        await Telephone.FillAsync(telephone);
        await Password.FillAsync(password);
        await Confirm.FillAsync(password);
        await Agree.CheckAsync(new() { Force = true });
        return await SubmitAsync();
    }

    public async Task<AccountPages> LoginAsync(string email, string password)
    {
        await Email.FillAsync(email);
        await Password.FillAsync(password);
        return await SubmitAsync();
    }

    public async Task<AccountPages> SubmitAsync()
    {
        await Submit.ClickAsync();
        await ContentHeading.WaitForAsync();
        return this;
    }

    public async Task<IReadOnlyList<string>> FieldErrorsAsync() =>
        (await FieldErrors.AllInnerTextsAsync()).Select(t => t.Trim()).Where(t => t.Length > 0).ToList();
}
