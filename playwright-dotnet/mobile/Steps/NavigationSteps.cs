using MobileStoreTests.Pages;
using MobileStoreTests.Support;
using NUnit.Framework;
using Reqnroll;
using static Microsoft.Playwright.Assertions;

namespace MobileStoreTests.Steps;

[Binding]
public sealed class NavigationSteps
{
    private readonly ScenarioState _state;

    public NavigationSteps(ScenarioState state)
    {
        _state = state;
    }

    [Given("I open the store on a phone")]
    public async Task GivenIOpenTheStoreOnAPhone()
    {
        _state.Current = await new StorePage(_state.Page).OpenAsync();
    }

    [Given("I open the menu")]
    [When("I open the menu")]
    public Task WhenIOpenTheMenu() => _state.RequirePage().OpenMenuAsync();

    [When("I choose the {string} category")]
    public async Task WhenIChooseTheCategory(string name)
    {
        _state.Current = await _state.RequirePage().ChooseCategoryAsync(name);
    }

    [When("I search for {string}")]
    public async Task WhenISearchFor(string term)
    {
        _state.Current = await _state.RequirePage().SearchAsync(term);
    }

    [Then("the viewport is narrower than {int} pixels")]
    public async Task ThenTheViewportIsNarrowerThanPixels(int max)
    {
        Assert.That(await _state.RequirePage().ViewportWidthAsync(), Is.LessThan(max), "Viewport width");
    }

    [Then("the menu button is visible")]
    public async Task ThenTheMenuButtonIsVisible()
    {
        Assert.That(await _state.RequirePage().IsMenuButtonVisibleAsync(), Is.True, "Hamburger button visible");
    }

    [Then("the category menu is collapsed")]
    public async Task ThenTheCategoryMenuIsCollapsed()
    {
        Assert.That(await _state.RequirePage().IsMenuCollapsedAsync(), Is.True, "Menu collapsed");
    }

    [Then("the category menu lists:")]
    public async Task ThenTheCategoryMenuLists(DataTable table)
    {
        var categories = await _state.RequirePage().MenuCategoriesAsync();
        foreach (var c in ScenarioState.Column(table))
        {
            Assert.That(categories, Does.Contain(c));
        }
    }

    [Then("the category page heading is {string}")]
    public async Task ThenTheCategoryPageHeadingIs(string heading)
    {
        Assert.That(await ((CategoryPage)_state.RequirePage()).HeadingAsync(), Is.EqualTo(heading), "Category heading");
    }

    [Then("the search heading is {string}")]
    public async Task ThenTheSearchHeadingIs(string heading)
    {
        Assert.That(await ((SearchPage)_state.RequirePage()).HeadingAsync(), Is.EqualTo(heading), "Search heading");
    }

    [Then("the products listed are:")]
    public async Task ThenTheProductsListedAre(DataTable table)
    {
        Assert.That(await _state.RequirePage().ProductNamesAsync(), Is.EqualTo(ScenarioState.Column(table)), "Products listed");
    }

    [Then("I see the message {string}")]
    public async Task ThenISeeTheMessage(string message)
    {
        // Content messages appear after AJAX reloads (e.g. emptying the cart), so wait for the expected text.
        await Expect(_state.RequirePage().ContentMessage.Filter(new() { HasText = message })).ToBeVisibleAsync();
    }
}
