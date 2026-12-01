using MobileStoreTests.Pages;
using MobileStoreTests.Support;
using NUnit.Framework;
using Reqnroll;

namespace MobileStoreTests.Steps;

[Binding]
public sealed class CartSteps
{
    private readonly ScenarioState _state;

    public CartSteps(ScenarioState state)
    {
        _state = state;
    }

    [Given("I open the {string} product page")]
    public async Task GivenIOpenTheProductPage(string name)
    {
        var phones = await (await _state.RequirePage().OpenMenuAsync()).ChooseCategoryAsync("Phones & PDAs");
        _state.Product = await phones.OpenProductAsync(name);
    }

    [Given("I add the product to the cart")]
    [When("I add the product to the cart")]
    public Task WhenIAddTheProductToTheCart() => _state.RequireProduct().AddToCartAsync();

    [Given("I open the cart page")]
    [When("I open the cart page")]
    public async Task WhenIOpenTheCartPage()
    {
        _state.Cart = await new CartPage(_state.Page).OpenAsync();
    }

    [When("I change the quantity of {string} to {int}")]
    public Task WhenIChangeTheQuantityOfTo(string product, int quantity) => _state.RequireCart().SetQuantityAsync(product, quantity);

    [When("I remove {string} from the cart")]
    public Task WhenIRemoveFromTheCart(string product) => _state.RequireCart().RemoveAsync(product);

    [Then("the product name is {string}")]
    public async Task ThenTheProductNameIs(string name)
    {
        Assert.That(await _state.RequireProduct().NameAsync(), Is.EqualTo(name), "Product name");
    }

    [Then("the product price is {string}")]
    public async Task ThenTheProductPriceIs(string price)
    {
        Assert.That(await _state.RequireProduct().PriceAsync(), Is.EqualTo(price), "Product price");
    }

    [Then("I see the success message {string}")]
    public async Task ThenISeeTheSuccessMessage(string message)
    {
        Assert.That(await _state.RequirePage().SuccessMessageAsync(), Is.EqualTo(message), "Success message");
    }

    [Then("the header cart total is {string}")]
    public async Task ThenTheHeaderCartTotalIs(string total)
    {
        Assert.That(await _state.RequirePage().HeaderCartTotalAsync(), Is.EqualTo(total), "Header cart total");
    }

    [Then("the cart lists {string} with quantity {int} and total {string}")]
    public async Task ThenTheCartListsWithQuantityAndTotal(string product, int quantity, string total)
    {
        var cart = _state.RequireCart();
        await Assert.MultipleAsync(async () =>
        {
            Assert.That(await cart.QuantityAsync(product), Is.EqualTo(quantity.ToString()), "Quantity");
            Assert.That(await cart.LineTotalAsync(product), Is.EqualTo(total), "Line total");
        });
    }
}
