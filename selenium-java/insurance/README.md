# Vehicle Insurance Quote UI Automation (Selenium + Java, Cucumber BDD)

Selenium 4 / Cucumber-JVM / TestNG framework for the public Tricentis Vehicle Insurance sample app:
[sampleapp.tricentis.com/101/app.php](https://sampleapp.tricentis.com/101/app.php).
The app is a five-step automobile insurance quote: vehicle data, insurant data, product data,
price option and sending the quote by e-mail. No login is involved.

Scenarios are written in Gherkin under `src/test/resources/features`. Step definitions drive a
single `QuotePage` Page Object that maps plain-English field names (as used in the feature tables)
to the form, and a per-scenario `ScenarioContext` (injected by PicoContainer) carries state.
Every scenario starts a fresh browser.

A matching Playwright + C# (Reqnroll BDD) framework lives in the separate `insurance-playwright-dotnet` repository.

Notes on the app:

- The form must be entered through the home page (`index.php`, Automobile link). Opening `app.php`
  directly leaves the vehicle type undefined, the hidden truck/motorcycle fields then count as
  required, and the price table never appears.
- Yearly prices are formatted with thousands separators (for example 1,448.00).
- Radios and checkboxes (gender, hobbies, optional products, price option) are custom-styled, so the
  page object clicks their labels.
- Date fields open a jQuery UI date picker; the page object types the date and closes the picker with Escape.
- Validation messages come from the idealforms library (`Must be a number between 1 and 2000`,
  `Must be only digits`, ...) plus three custom rules for dates and age.

## Features and scenarios (14)

| Feature (tag) | Scenario |
|---|---|
| vehicle (`@vehicle`) | Make dropdown offers the supported manufacturers |
| vehicle | Valid vehicle data leads to the insurant data step |
| vehicle | Engine performance outside the allowed range is rejected |
| vehicle | Date of manufacture must be in the past |
| insurant (`@insurant`) | Valid insurant data leads to the product data step |
| insurant | Insurant must be between 18 and 70 years of age |
| insurant | Zip code must be digits |
| insurant | Valid product data leads to the price options |
| insurant | Start date must be more than one month in the future |
| quote (`@quote`) | Any price option can be selected (Silver, Gold, Platinum, Ultimate) |
| quote | Sending the quote with valid contact details succeeds |
| quote | Confirm password must match the password |
| quote | E-mail must be a valid address |

## Running

Requirements: JDK 17 or newer, Maven 3.9, Chrome (default), Edge or Firefox.
Selenium Manager downloads the matching driver automatically.

```powershell
mvn test
```

Run one feature by tag:

```powershell
mvn test "-Dcucumber.filter.tags=@quote"
```

| Property | Env var | Default |
|---|---|---|
| `browser` | `BROWSER` | `chrome` (`edge`, `firefox`) |
| `headless` | `HEADLESS` | `true` |
| `base.url` | `BASE_URL` | `https://sampleapp.tricentis.com/101` |
| `cucumber.filter.tags` | | all scenarios |

Reports: `target/cucumber-reports/cucumber.html` (failed scenarios include a screenshot) and
`target/cucumber-reports/cucumber.json`.

## Continuous integration

`.github/workflows/ui-tests.yml` runs the suite headless on Chrome for every push and pull request to `main` and uploads the Cucumber report.

## Layout

```
pom.xml
src/main/java/com/tricentis/
  config/ConfigReader.java          settings with property/env overrides
  driver/DriverFactory.java         thread-safe WebDriver per scenario
  pages/                            BasePage, QuotePage
src/test/java/com/tricentis/bdd/
  runners/TestRunner.java           Cucumber + TestNG entry point, report plugins
  hooks/Hooks.java                  browser per scenario, screenshot on failure
  context/ScenarioContext.java      state shared between steps
  steps/QuoteSteps.java
src/test/resources/
  features/                         vehicle, insurant, quote
  config.properties
```
