using Microsoft.Playwright;
using CuraTests.Support;

namespace CuraTests.Pages;

/// <summary>CURA home page with the Make Appointment button and the slide-out menu.</summary>
public class HomePage : BasePage
{
    public HomePage(IPage page) : base(page)
    {
    }

    public ILocator MakeAppointmentButton => Page.Locator("#btn-make-appointment");

    public async Task<HomePage> OpenAsync()
    {
        await Page.GotoAsync(TestConfig.BaseUrl.TrimEnd('/') + "/");
        return await WaitForLoadAsync();
    }

    public async Task<HomePage> WaitForLoadAsync()
    {
        await MakeAppointmentButton.WaitForAsync();
        return this;
    }

    public Task<bool> IsDisplayedAsync() => MakeAppointmentButton.IsVisibleAsync();

    /// <summary>Clicking Make Appointment opens the login page when logged out, or the appointment form when logged in.</summary>
    public Task ClickMakeAppointmentAsync() => MakeAppointmentButton.ClickAsync();
}
