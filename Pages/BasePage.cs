using Microsoft.Playwright;

namespace XyzBankTests.Pages;

public abstract class BasePage
{
    protected BasePage(IPage page)
    {
        Page = page;
    }

    public IPage Page { get; }

    public string Url => Page.Url;

    protected ILocator HomeButton => Page.Locator("button.home");
    protected ILocator LogoutButton => Page.Locator("button.logout");
}
