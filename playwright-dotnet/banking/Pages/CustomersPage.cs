using Microsoft.Playwright;
using static Microsoft.Playwright.Assertions;

namespace XyzBankTests.Pages;

/// <summary>Customers list (#/manager/list) with search and delete.</summary>
public class CustomersPage : BasePage
{
    public CustomersPage(IPage page) : base(page)
    {
    }

    private ILocator SearchInput => Page.Locator("input[ng-model='searchCustomer']");
    public ILocator Rows => Page.Locator("table tbody tr");

    public async Task<CustomersPage> WaitForLoadAsync()
    {
        await SearchInput.WaitForAsync();
        await Rows.First.WaitForAsync();
        return this;
    }

    public async Task<CustomersPage> SearchAsync(string text)
    {
        await SearchInput.FillAsync(text);
        return this;
    }

    /// <summary>Each row as [first name, last name, post code, account numbers].</summary>
    public async Task<IReadOnlyList<IReadOnlyList<string>>> RowsAsync()
    {
        var result = new List<IReadOnlyList<string>>();
        foreach (var row in await Rows.AllAsync())
        {
            result.Add((await row.Locator("td").AllInnerTextsAsync()).Take(4).Select(t => t.Trim()).ToList());
        }
        return result;
    }

    public async Task<IReadOnlyList<string>> FullNamesAsync() =>
        (await RowsAsync()).Select(r => $"{r[0]} {r[1]}").ToList();

    public async Task<CustomersPage> DeleteCustomerAsync(string firstName)
    {
        var before = await Rows.CountAsync();
        await Rows.Filter(new() { Has = Page.Locator("td:first-child", new() { HasText = firstName }) })
            .GetByRole(AriaRole.Button, new() { Name = "Delete" })
            .ClickAsync();
        await Expect(Rows).ToHaveCountAsync(before - 1);
        return this;
    }
}
