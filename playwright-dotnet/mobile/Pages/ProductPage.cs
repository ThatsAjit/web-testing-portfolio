using Microsoft.Playwright;
using static Microsoft.Playwright.Assertions;

namespace MobileStoreTests.Pages;

/// <summary>Product details (route=product/product).</summary>
public class ProductPage : StorePage
{
    public ProductPage(IPage page) : base(page)
    {
    }

    private ILocator Name => Page.Locator("#content h1").First;
    private ILocator Price => Page.Locator("#content .list-unstyled h2").First;
    private ILocator AddToCartButton => Page.Locator("#button-cart");

    public async Task<ProductPage> WaitForLoadAsync()
    {
        await AddToCartButton.WaitForAsync();
        // The store binds its button handlers in scripts loaded at the end of the page; wait for the load event.
        await Page.WaitForLoadStateAsync(LoadState.Load);
        return this;
    }

    public async Task<string> NameAsync() => (await Name.InnerTextAsync()).Trim();

    public async Task<string> PriceAsync() => (await Price.InnerTextAsync()).Trim();

    /// <summary>Adds one unit; the store confirms with an AJAX alert and updates the header cart total.</summary>
    public async Task<ProductPage> AddToCartAsync()
    {
        await AddToCartButton.ClickAsync();
        await SuccessAlert.WaitForAsync();
        await Expect(CartTotal).Not.ToHaveTextAsync(new System.Text.RegularExpressions.Regex("^\\s*0 item"));
        return this;
    }
}
