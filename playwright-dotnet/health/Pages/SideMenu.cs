using Microsoft.Playwright;

namespace CuraTests.Pages;

/// <summary>The hamburger menu (#menu-toggle) that slides in #sidebar-wrapper with Home, Login or History/Profile/Logout.</summary>
public class SideMenu : BasePage
{
    public SideMenu(IPage page) : base(page)
    {
    }

    private ILocator Toggle => Page.Locator("#menu-toggle");
    private ILocator Links => Page.Locator("#sidebar-wrapper a:not(#menu-close)");

    public async Task<SideMenu> OpenAsync()
    {
        await Toggle.ClickAsync();
        await Links.First.WaitForAsync();
        return this;
    }

    public async Task<IReadOnlyList<string>> LinksAsync() =>
        (await Links.AllInnerTextsAsync()).Select(t => t.Trim()).Where(t => t.Length > 0).ToList();

    public Task ChooseAsync(string linkText) =>
        Page.Locator("#sidebar-wrapper a").Filter(new() { HasText = linkText }).First.ClickAsync();
}
