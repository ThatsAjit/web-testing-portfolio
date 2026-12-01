using Microsoft.Playwright;

namespace MobileStoreTests.Pages;

/// <summary>Category listing (route=product/category), e.g. Phones &amp; PDAs.</summary>
public class CategoryPage : StorePage
{
    public CategoryPage(IPage page) : base(page)
    {
    }

    private ILocator Heading => Page.Locator("#content h2").First;

    public async Task<CategoryPage> WaitForLoadAsync()
    {
        await Heading.WaitForAsync();
        await Page.WaitForLoadStateAsync(LoadState.Load);
        return this;
    }

    public async Task<string> HeadingAsync() => (await Heading.InnerTextAsync()).Trim();
}
