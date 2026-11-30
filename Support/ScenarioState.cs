using Microsoft.Playwright;
using CuraTests.Pages;

namespace CuraTests.Support;

/// <summary>
/// State shared between step classes within one scenario. Reqnroll's context injection creates
/// a fresh instance per scenario and passes it to every binding class that takes it in its constructor.
/// </summary>
public class ScenarioState
{
    public IPage Page { get; set; } = null!;
    public HomePage? Home { get; set; }
    public LoginPage? Login { get; set; }
    public AppointmentPage? Appointment { get; set; }
    public ConfirmationPage? Confirmation { get; set; }
    public HistoryPage? History { get; set; }

    /// <summary>Messages from every JS alert raised during the scenario, most recent last.</summary>
    public List<string> Alerts { get; } = new();

    public HomePage RequireHome() => Home ?? throw new InvalidOperationException("The home page has not been opened in this scenario.");
    public LoginPage RequireLogin() => Login ?? throw new InvalidOperationException("The login page is not open.");
    public AppointmentPage RequireAppointment() => Appointment ?? throw new InvalidOperationException("The appointment form is not open.");
    public ConfirmationPage RequireConfirmation() => Confirmation ?? throw new InvalidOperationException("No appointment confirmation is open.");
    public HistoryPage RequireHistory() => History ?? throw new InvalidOperationException("The history page is not open.");
}
