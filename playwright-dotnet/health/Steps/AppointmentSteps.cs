using CuraTests.Pages;
using CuraTests.Support;
using NUnit.Framework;
using Reqnroll;

namespace CuraTests.Steps;

[Binding]
public sealed class AppointmentSteps
{
    /// <summary>Maps the plain-English keys used in feature tables to the ids on the confirmation page.</summary>
    internal static readonly Dictionary<string, string> ConfirmationIds = new()
    {
        ["facility"] = "facility",
        ["readmission"] = "hospital_readmission",
        ["program"] = "program",
        ["visit date"] = "visit_date",
        ["comment"] = "comment",
    };

    private readonly ScenarioState _state;

    public AppointmentSteps(ScenarioState state)
    {
        _state = state;
    }

    /// <summary>Reqnroll treats the first row of a table as a header; these tables are vertical key/value pairs.</summary>
    internal static Dictionary<string, string> KeyValues(DataTable table)
    {
        var map = table.Rows.ToDictionary(r => r[0], r => r[1]);
        map[table.Header.ElementAt(0)] = table.Header.ElementAt(1);
        return map;
    }

    /// <summary>Fills only the keys present in the table; everything else keeps the form's default.</summary>
    [Given("I book an appointment with:")]
    [When("I book an appointment with:")]
    public async Task WhenIBookAnAppointmentWith(DataTable table)
    {
        var form = KeyValues(table);
        var page = _state.RequireAppointment();
        if (form.TryGetValue("facility", out var facility)) await page.SelectFacilityAsync(facility);
        if (form.TryGetValue("readmission", out var readmission)) await page.SetReadmissionAsync(readmission.Equals("Yes", StringComparison.OrdinalIgnoreCase));
        if (form.TryGetValue("program", out var program)) await page.SelectProgramAsync(program);
        if (form.TryGetValue("visit date", out var date)) await page.SetVisitDateAsync(date);
        if (form.TryGetValue("comment", out var comment)) await page.SetCommentAsync(comment);

        if (form.ContainsKey("visit date"))
        {
            _state.Confirmation = await page.BookAsync();
        }
        else
        {
            await page.ClickBookAsync();
        }
    }

    [Given("I click Go to Homepage")]
    [When("I click Go to Homepage")]
    public async Task WhenIClickGoToHomepage()
    {
        _state.Home = await _state.RequireConfirmation().GoToHomepageAsync();
    }

    [Then("the facility dropdown lists:")]
    public async Task ThenTheFacilityDropdownLists(DataTable table)
    {
        var expected = new List<string> { table.Header.First() };
        expected.AddRange(table.Rows.Select(r => r[0]));
        Assert.That(await _state.RequireAppointment().FacilitiesAsync(), Is.EqualTo(expected), "Facilities");
    }

    [Then("I see the appointment confirmation")]
    public async Task ThenISeeTheAppointmentConfirmation()
    {
        Assert.That(await _state.RequireConfirmation().IsDisplayedAsync(), Is.True, "Appointment Confirmation heading is shown");
    }

    [Then("the confirmation shows:")]
    public async Task ThenTheConfirmationShows(DataTable table)
    {
        var page = _state.RequireConfirmation();
        foreach (var (key, value) in KeyValues(table))
        {
            Assert.That(await page.FieldAsync(ConfirmationIds[key]), Is.EqualTo(value ?? ""), key);
        }
    }

    [Then("I stay on the appointment form")]
    public async Task ThenIStayOnTheAppointmentForm()
    {
        Assert.That(await _state.RequireAppointment().IsDisplayedAsync(), Is.True, "Appointment form still shown");
        Assert.That(await new ConfirmationPage(_state.Page).IsDisplayedAsync(), Is.False, "No confirmation shown");
    }
}
