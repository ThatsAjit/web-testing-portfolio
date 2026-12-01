# CURA Healthcare UI Automation (Selenium + Java, Cucumber BDD)

Selenium 4 / Cucumber-JVM / TestNG framework for the public CURA Healthcare Service demo:
[katalon-demo-cura.herokuapp.com](https://katalon-demo-cura.herokuapp.com/).
Covers patient login, booking an appointment (facility, readmission, programme, visit date,
comment), the confirmation page, the appointment history and logout.

The demo account (John Doe / ThisIsNotAPassword) is printed on the app's own login page and is
kept in `config.properties` (`demo.username`, `demo.password`, overridable by `DEMO_USERNAME` /
`DEMO_PASSWORD`). It is not a secret.

Scenarios are written in Gherkin under `src/test/resources/features`. Step definitions drive Page
Objects, and a per-scenario `ScenarioContext` (injected by PicoContainer) carries state between steps.

CURA keeps the login and the booked appointments in a server-side session tied to the browser cookie.
Every scenario starts a fresh browser, so each scenario starts logged out with an empty history.

A matching Playwright + C# (Reqnroll BDD) framework lives in the separate `health-playwright-dotnet` repository.

Known quirks:

- The visit date field uses a Bootstrap date picker that re-parses the text on blur and wipes some
  typed dates. `AppointmentPage` sets the value without focusing the field, so the picker stays closed
  and the date survives submit.
- With Chrome 158 / ChromeDriver 158 on Windows, synthetic clicks and keystrokes stopped reaching the
  CURA pages a second or two after login (JavaScript execution kept working, and the Playwright suite
  for the same app was unaffected). The page objects therefore drive the DOM through JavaScript
  (`BasePage.jsClick` / `jsSetValue`). `element.click()` on the submit button still runs the browser's
  required-field validation, so the "visit date is required" scenario remains meaningful.

## Features and scenarios (12)

| Feature (tag) | Scenario |
|---|---|
| login (`@login`) | Make Appointment without logging in redirects to the login page |
| login | Logging in with the demo account opens the appointment form |
| login | Logging in with wrong credentials shows an error |
| login | Logout returns to the home page |
| appointment (`@appointment`) | Facility dropdown lists the three centers |
| appointment | Booking with every field set shows a matching confirmation |
| appointment | Booking with only the required date keeps the defaults |
| appointment | Visit date is required |
| appointment | Go to Homepage returns to the home page after booking |
| history (`@history`) | A fresh session has no appointment history |
| history | A booked appointment appears in the history |
| history | Several bookings are listed in order |

## Running

Requirements: JDK 17 or newer, Maven 3.9, Chrome (default), Edge or Firefox.
Selenium Manager downloads the matching driver automatically.

```powershell
mvn test
```

Run one feature by tag:

```powershell
mvn test "-Dcucumber.filter.tags=@appointment"
```

| Property | Env var | Default |
|---|---|---|
| `browser` | `BROWSER` | `chrome` (`edge`, `firefox`) |
| `headless` | `HEADLESS` | `true` |
| `base.url` | `BASE_URL` | `https://katalon-demo-cura.herokuapp.com` |
| `demo.username` / `demo.password` | `DEMO_USERNAME` / `DEMO_PASSWORD` | the published demo account |
| `cucumber.filter.tags` | | all scenarios |

Reports: `target/cucumber-reports/cucumber.html` (failed scenarios include a screenshot) and
`target/cucumber-reports/cucumber.json`.

## Continuous integration

`.github/workflows/ui-tests.yml` runs the suite headless on Chrome for every push and pull request to `main` and uploads the Cucumber report.

## Layout

```
pom.xml
src/main/java/com/cura/
  config/ConfigReader.java          settings with property/env overrides
  driver/DriverFactory.java         thread-safe WebDriver per scenario
  pages/                            BasePage, HomePage, LoginPage, AppointmentPage,
                                    ConfirmationPage, HistoryPage, SideMenu
src/test/java/com/cura/bdd/
  runners/TestRunner.java           Cucumber + TestNG entry point, report plugins
  hooks/Hooks.java                  browser per scenario, screenshot on failure
  context/ScenarioContext.java      state shared between steps
  steps/                            LoginSteps, AppointmentSteps, HistorySteps
src/test/resources/
  features/                         login, appointment, history
  config.properties
```
