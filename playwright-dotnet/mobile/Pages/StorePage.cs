using Microsoft.Playwright;
using MobileStoreTests.Support;

namespace MobileStoreTests.Pages;

/// <summary>The store's responsive header shared by every page: hamburger menu, search box, cart total, account links.</summary>
public class StorePage : BasePage
{
    public StorePage(IPage page) : base(page)
    {
    }

    public ILocator MenuButton => Page.Locator("#menu .navbar-toggle");
    public ILocator MenuPanel => Page.Locator("#menu .navbar-collapse");
    private ILocator MenuCategories => Page.Locator("#menu .navbar-collapse > ul > li > a");
    private ILocator SearchInput => Page.Locator("#search input[name='search']");
    private ILocator SearchButton => Page.Locator("#search button");
    public ILocator CartTotal => Page.Locator("#cart-total");
    public ILocator ContentHeading => Page.Locator("#content h1, #content h2").First;
    public ILocator ContentMessage => Page.Locator("#content > p");
    public ILocator SuccessAlert => Page.Locator(".alert-success");
    public ILocator WarningAlert => Page.Locator(".alert-danger");
    public ILocator ProductLinks => Page.Locator(".product-thumb h4 a");

    public async Task<StorePage> OpenAsync()
    {
        await Page.GotoAsync(TestConfig.BaseUrl.TrimEnd('/') + "/");
        await MenuButton.WaitForAsync();
        return this;
    }

    public Task<int> ViewportWidthAsync() => Page.EvaluateAsync<int>("() => window.innerWidth");

    public Task<bool> IsMenuButtonVisibleAsync() => MenuButton.IsVisibleAsync();

    public async Task<bool> IsMenuCollapsedAsync() => !await MenuPanel.IsVisibleAsync();

    public async Task<StorePage> OpenMenuAsync()
    {
        await MenuButton.ClickAsync();
        await MenuPanel.WaitForAsync();
        return this;
    }

    public async Task<IReadOnlyList<string>> MenuCategoriesAsync() =>
        (await MenuCategories.AllInnerTextsAsync()).Select(t => t.Trim()).Where(t => t.Length > 0).ToList();

    public async Task<CategoryPage> ChooseCategoryAsync(string name)
    {
        await Page.Locator("#menu ul > li > a").Filter(new() { HasText = name }).First.ClickAsync();
        return await new CategoryPage(Page).WaitForLoadAsync();
    }

    public async Task<SearchPage> SearchAsync(string term)
    {
        await SearchInput.FillAsync(term);
        await SearchButton.ClickAsync();
        return await new SearchPage(Page).WaitForLoadAsync();
    }

    public async Task<string> HeaderCartTotalAsync() => (await CartTotal.InnerTextAsync()).Trim();

    /// <summary>First h1/h2 in the content area, e.g. "Your Account Has Been Created!" or "My Account".</summary>
    public async Task<string> PageHeadingAsync() => (await ContentHeading.InnerTextAsync()).Trim();

    public async Task<string> ContentMessageAsync() => (await ContentMessage.First.InnerTextAsync()).Trim();

    /// <summary>Alert text without the dismiss "×".</summary>
    public async Task<string> SuccessMessageAsync() => StripClose(await SuccessAlert.InnerTextAsync());

    public async Task<string> WarningMessageAsync() => StripClose(await WarningAlert.InnerTextAsync());

    private static string StripClose(string alert) => alert.Replace("×", "").Trim();

    public async Task<IReadOnlyList<string>> ProductNamesAsync() =>
        (await ProductLinks.AllInnerTextsAsync()).Select(t => t.Trim()).ToList();

    public async Task<ProductPage> OpenProductAsync(string name)
    {
        await ProductLinks.Filter(new() { HasText = name }).First.ClickAsync();
        return await new ProductPage(Page).WaitForLoadAsync();
    }
}
