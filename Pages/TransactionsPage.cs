using Microsoft.Playwright;
using static Microsoft.Playwright.Assertions;

namespace XyzBankTests.Pages;

/// <summary>Transaction history (#/listTx). Rows are rendered shortly after the page opens.</summary>
public class TransactionsPage : BasePage
{
    public TransactionsPage(IPage page) : base(page)
    {
    }

    private ILocator BackButton => Page.Locator("button[ng-click='back()']");
    private ILocator ResetButton => Page.Locator("button[ng-click='reset()']");
    public ILocator Rows => Page.Locator("table tbody tr");

    public async Task<TransactionsPage> WaitForLoadAsync()
    {
        await BackButton.WaitForAsync();
        return this;
    }

    public async Task<TransactionsPage> WaitForRowsAsync(int expectedCount)
    {
        await Expect(Rows).ToHaveCountAsync(expectedCount);
        return this;
    }

    /// <summary>Each row as [date-time, amount, type].</summary>
    public async Task<IReadOnlyList<IReadOnlyList<string>>> RowsAsync()
    {
        var result = new List<IReadOnlyList<string>>();
        foreach (var row in await Rows.AllAsync())
        {
            result.Add((await row.Locator("td").AllInnerTextsAsync()).Select(t => t.Trim()).ToList());
        }
        return result;
    }

    public async Task<TransactionsPage> ResetAsync()
    {
        await ResetButton.ClickAsync();
        await Expect(Rows).ToHaveCountAsync(0);
        return this;
    }

    public async Task<AccountPage> BackAsync()
    {
        await BackButton.ClickAsync();
        return await new AccountPage(Page).WaitForLoadAsync();
    }
}
