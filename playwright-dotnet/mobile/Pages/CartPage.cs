using Microsoft.Playwright;
using MobileStoreTests.Support;
using static Microsoft.Playwright.Assertions;

namespace MobileStoreTests.Pages;

/// <summary>Shopping cart (route=checkout/cart). Each product is a table row with a quantity input, update and remove buttons.</summary>
public class CartPage : StorePage
{
    public CartPage(IPage page) : base(page)
    {
    }

    public async Task<CartPage> OpenAsync()
    {
        await Page.GotoAsync(TestConfig.BaseUrl.TrimEnd('/') + "/index.php?route=checkout/cart");
        await Page.Locator("#content").WaitForAsync();
        await Page.WaitForLoadStateAsync(LoadState.Load);
        return this;
    }

    private ILocator Row(string productName) =>
        Page.Locator("#content table tr").Filter(new() { Has = Page.Locator("td a", new() { HasText = productName }) });

    public async Task<bool> HasRowAsync(string productName) => await Row(productName).CountAsync() > 0;

    public Task<string> QuantityAsync(string productName) =>
        Row(productName).Locator("input[name^='quantity']").InputValueAsync();

    /// <summary>Last cell of the row: the line total, e.g. "$122.00".</summary>
    public async Task<string> LineTotalAsync(string productName) =>
        (await Row(productName).Locator("td").Last.InnerTextAsync()).Trim();

    public async Task<CartPage> SetQuantityAsync(string productName, int quantity)
    {
        var row = Row(productName);
        await row.Locator("input[name^='quantity']").FillAsync(quantity.ToString());
        await row.Locator("button[data-original-title='Update']").ClickAsync();
        await Expect(Row(productName).Locator("input[name^='quantity']")).ToHaveValueAsync(quantity.ToString());
        return this;
    }

    public async Task<CartPage> RemoveAsync(string productName)
    {
        await Row(productName).Locator("button[data-original-title='Remove']").ClickAsync();
        await Expect(Row(productName)).ToHaveCountAsync(0);
        return this;
    }
}
