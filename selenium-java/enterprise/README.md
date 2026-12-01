# OrangeHRM Enterprise UI Automation (Selenium + Java, Cucumber BDD)

Selenium 4 / Cucumber-JVM / TestNG framework for the public OrangeHRM open-source demo, an
enterprise HR management system:
[opensource-demo.orangehrmlive.com](https://opensource-demo.orangehrmlive.com/web/index.php/auth/login).
Covers login and logout, the main navigation, the PIM employee list (add, search by id, required
fields) and the Admin user management list (search by username).

The demo account (Admin / admin123) is printed on the app's own login page and is kept in
`config.properties` (`demo.username`, `demo.password`, overridable by `DEMO_USERNAME` /
`DEMO_PASSWORD`). It is not a secret.

Scenarios are written in Gherkin under `src/test/resources/features`. Step definitions drive Page
Objects (a shared `AppPage` for the signed-in chrome, a `RecordListPage` base for list screens), and a
per-scenario `ScenarioContext` (injected by PicoContainer) carries state. Every scenario starts a
fresh browser.

A matching Playwright + C# (Reqnroll BDD) framework lives in the separate `enterprise-playwright-dotnet` repository.

Notes on the app:

- It is a shared public demo that other people use at the same time and that is reset periodically,
  so scenarios create their own uniquely named employees and never depend on existing records
  beyond "at least one".
- OrangeHRM inputs have no ids; filter inputs are located under their label text.
- The demo can be slow, so waits are 30 seconds and list screens wait for the loading spinner to go.

## Features and scenarios (12)

| Feature (tag) | Scenario |
|---|---|
| login (`@login`) | Login page shows the demo account hint |
| login | Logging in with the demo account opens the dashboard |
| login | Logging in with wrong credentials shows an error |
| login | Logout returns to the login page |
| pim (`@pim`) | Employee list shows existing records |
| pim | Adding an employee opens their personal details |
| pim | A newly added employee can be found by employee id |
| pim | Searching for an unknown employee id finds nothing |
| pim | First and last name are required to add an employee |
| admin (`@admin`) | User management lists system users |
| admin | The Admin account can be found by username |
| admin | Searching for an unknown username finds nothing |

## Running

Requirements: JDK 17 or newer, Maven 3.9, Chrome (default), Edge or Firefox.
Selenium Manager downloads the matching driver automatically.

```powershell
mvn test
```

Run one feature by tag:

```powershell
mvn test "-Dcucumber.filter.tags=@pim"
```

| Property | Env var | Default |
|---|---|---|
| `browser` | `BROWSER` | `chrome` (`edge`, `firefox`) |
| `headless` | `HEADLESS` | `true` |
| `base.url` | `BASE_URL` | `https://opensource-demo.orangehrmlive.com` |
| `demo.username` / `demo.password` | `DEMO_USERNAME` / `DEMO_PASSWORD` | the published demo account |
| `cucumber.filter.tags` | | all scenarios |

Reports: `target/cucumber-reports/cucumber.html` (failed scenarios include a screenshot) and
`target/cucumber-reports/cucumber.json`.

## Continuous integration

`.github/workflows/ui-tests.yml` runs the suite headless on Chrome for every push and pull request to `main` and uploads the Cucumber report.

## Layout

```
pom.xml
src/main/java/com/orangehrm/
  config/ConfigReader.java          settings with property/env overrides
  driver/DriverFactory.java         thread-safe WebDriver per scenario
  pages/                            BasePage, LoginPage, AppPage, DashboardPage, RecordListPage,
                                    EmployeeListPage, AddEmployeePage, PersonalDetailsPage, UsersPage
src/test/java/com/orangehrm/bdd/
  runners/TestRunner.java           Cucumber + TestNG entry point, report plugins
  hooks/Hooks.java                  browser per scenario, screenshot on failure
  context/ScenarioContext.java      state shared between steps
  steps/                            LoginSteps, PimSteps, AdminSteps
src/test/resources/
  features/                         login, pim, admin
  config.properties
```
