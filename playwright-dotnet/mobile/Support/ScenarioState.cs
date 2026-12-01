using Microsoft.Playwright;
using MobileStoreTests.Pages;
using Reqnroll;

namespace MobileStoreTests.Support;

/// <summary>
/// State shared between step classes within one scenario. Reqnroll's context injection creates
/// a fresh instance per scenario and passes it to every binding class that takes it in its constructor.
/// </summary>
public class ScenarioState
{
    public IPage Page { get; set; } = null!;

    /// <summary>Whatever store page is current; every page object shares the header behaviour.</summary>
    public StorePage? Current { get; set; }

    private ProductPage? _product;
    private CartPage? _cart;
    private AccountPages? _account;

    public ProductPage? Product { get => _product; set { _product = value; Current = value; } }
    public CartPage? Cart { get => _cart; set { _cart = value; Current = value; } }
    public AccountPages? Account { get => _account; set { _account = value; Current = value; } }

    public string? RegisteredEmail { get; set; }
    public string? RegisteredPassword { get; set; }

    /// <summary>Messages from every JS alert raised during the scenario, most recent last.</summary>
    public List<string> Alerts { get; } = new();

    public StorePage RequirePage() => Current ?? throw new InvalidOperationException("The store has not been opened in this scenario.");
    public ProductPage RequireProduct() => Product ?? throw new InvalidOperationException("No product page is open.");
    public CartPage RequireCart() => Cart ?? throw new InvalidOperationException("The cart page is not open.");
    public AccountPages RequireAccount() => Account ?? throw new InvalidOperationException("No account page is open.");

    /// <summary>Single-column table: Reqnroll treats the first row as a header, so include it.</summary>
    public static List<string> Column(DataTable table)
    {
        var list = new List<string> { table.Header.First() };
        list.AddRange(table.Rows.Select(r => r[0]));
        return list;
    }
}
