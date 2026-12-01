using Microsoft.Playwright;

namespace MobileStoreTests.Pages;

/// <summary>Search results (route=product/search).</summary>
public class SearchPage : StorePage
{
    public SearchPage(IPage page) : base(page)
    {
    }

    private ILocator Heading => Page.Locator("#content h1").First;

    public async Task<SearchPage> WaitForLoadAsync()
    {
        await Heading.WaitForAsync();
        return this;
    }

    public async Task<string> HeadingAsync() => (await Heading.InnerTextAsync()).Trim();
}
