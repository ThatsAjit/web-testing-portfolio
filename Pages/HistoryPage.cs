using Microsoft.Playwright;

namespace CuraTests.Pages;

/// <summary>History page (history.php#history): one panel per booked appointment in the current session.</summary>
public class HistoryPage : BasePage
{
    public HistoryPage(IPage page) : base(page)
    {
    }

    public ILocator Title => Page.Locator("h2", new() { HasText = "History" });
    public ILocator Panels => Page.Locator("#history .panel");
    private ILocator EmptyMessage => Page.Locator("#history p", new() { HasText = "No appointment" });

    public async Task<HistoryPage> WaitForLoadAsync()
    {
        await Title.WaitForAsync();
        return this;
    }

    public async Task<bool> IsEmptyAsync() => await EmptyMessage.CountAsync() > 0;

    public Task<int> CountAsync() => Panels.CountAsync();

    /// <summary>Keys: visit date, facility, readmission, program, comment.</summary>
    public async Task<IReadOnlyList<IReadOnlyDictionary<string, string>>> AppointmentsAsync()
    {
        var result = new List<IReadOnlyDictionary<string, string>>();
        foreach (var panel in await Panels.AllAsync())
        {
            result.Add(new Dictionary<string, string>
            {
                ["visit date"] = (await panel.Locator(".panel-heading").InnerTextAsync()).Trim(),
                ["facility"] = (await panel.Locator("#facility").InnerTextAsync()).Trim(),
                ["readmission"] = (await panel.Locator("#hospital_readmission").InnerTextAsync()).Trim(),
                ["program"] = (await panel.Locator("#program").InnerTextAsync()).Trim(),
                ["comment"] = (await panel.Locator("#comment").InnerTextAsync()).Trim(),
            });
        }
        return result;
    }
}
