using Microsoft.Playwright;

namespace CuraTests.Pages;

/// <summary>Make Appointment form (#appointment).</summary>
public class AppointmentPage : BasePage
{
    public AppointmentPage(IPage page) : base(page)
    {
    }

    public ILocator Facility => Page.Locator("#combo_facility");
    private ILocator Readmission => Page.Locator("#chk_hospotal_readmission");
    private ILocator VisitDate => Page.Locator("#txt_visit_date");
    private ILocator Comment => Page.Locator("#txt_comment");
    private ILocator BookButton => Page.Locator("#btn-book-appointment");

    public async Task<AppointmentPage> WaitForLoadAsync()
    {
        await Facility.WaitForAsync();
        return this;
    }

    public Task<bool> IsDisplayedAsync() => Facility.IsVisibleAsync();

    public async Task<IReadOnlyList<string>> FacilitiesAsync() =>
        (await Facility.Locator("option").AllInnerTextsAsync()).Select(t => t.Trim()).ToList();

    public Task SelectFacilityAsync(string facility) =>
        Facility.SelectOptionAsync(new SelectOptionValue { Label = facility });

    public Task SetReadmissionAsync(bool apply) => Readmission.SetCheckedAsync(apply);

    /// <summary>Medicare, Medicaid or None.</summary>
    public Task SelectProgramAsync(string program) =>
        Page.Locator($"#radio_program_{program.ToLowerInvariant()}").CheckAsync();

    /// <summary>
    /// The field has a Bootstrap date picker that re-parses the text on blur and wipes some typed dates.
    /// Setting the value without focusing the field keeps the picker closed, so the date survives submit.
    /// </summary>
    public Task SetVisitDateAsync(string ddMMyyyy) =>
        VisitDate.EvaluateAsync("(el, v) => { el.value = v; el.dispatchEvent(new Event('change', { bubbles: true })); }", ddMMyyyy);

    public Task SetCommentAsync(string comment) => Comment.FillAsync(comment);

    /// <summary>Clicks Book Appointment; with no visit date the browser's required-field check keeps us on the form.</summary>
    public Task ClickBookAsync() => BookButton.ClickAsync();

    public async Task<ConfirmationPage> BookAsync()
    {
        await ClickBookAsync();
        return await new ConfirmationPage(Page).WaitForLoadAsync();
    }
}
