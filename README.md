# XYZ Bank UI Automation (Selenium + Java, Cucumber BDD)

Selenium 4 / Cucumber-JVM / TestNG framework for the public XYZ Bank practice app:
[globalsqa.com/angularJs-protractor/BankingProject](https://www.globalsqa.com/angularJs-protractor/BankingProject/#/login).
Customers log in by picking a name (no password), so every flow is covered:
customer login, account switching, deposit, withdrawal, transaction history,
and the Bank Manager pages (add customer, open account, customers list with search and delete).

Scenarios are written in Gherkin under `src/test/resources/features`. Step
definitions drive Page Objects, and a per-scenario `ScenarioContext` (injected by
PicoContainer) carries state between steps.

The app keeps all of its data in browser localStorage. Every scenario starts a
fresh browser profile, so each scenario sees the five seed customers with zero balances.

A matching Playwright + C# (Reqnroll BDD) framework lives in the separate `banking-playwright-dotnet` repository.

Known app quirk: the Transactions page filters rows by a date range whose input
min/max are truncated to whole seconds. If two transactions, or the last
transaction and the moment the list is opened, fall in the same wall-clock
second, the range input fails validation and the list renders empty.
`AccountPage` waits for a new second before submitting a transaction and before
opening the list, so scenarios stay deterministic.

## Features and scenarios (17)

| Feature (tag) | Scenario |
|---|---|
| customer_login (`@customer`) | Customer dropdown lists the five seed customers |
| customer_login | Logging in shows the welcome name, first account, zero balance and currency |
| customer_login | Customer can switch between their accounts |
| customer_login | Logout returns to the customer login page |
| account_transactions (`@transactions`) | Deposit increases the balance and shows a success message |
| account_transactions | Withdrawal within the balance decreases it and shows a success message |
| account_transactions | Withdrawal above the balance is rejected and the balance is unchanged |
| account_transactions | Transactions list shows a credit and a debit in order |
| account_transactions | Reset clears the transaction history |
| account_transactions | Deposits are tracked per account |
| manager (`@manager`) | Adding a customer shows a success alert with the new id |
| manager | Adding an existing customer is rejected as a duplicate |
| manager | Opening an account for a customer shows the new account number |
| manager | Customers list shows the seed customers with their accounts |
| manager | Search filters the customers list |
| manager | Deleting a customer removes the row |
| end_to_end (`@e2e`) | A customer created by the manager can log in, deposit and see the transaction |

## Running

Requirements: JDK 17 or newer, Maven 3.9, Chrome (default), Edge or Firefox.
Selenium Manager downloads the matching driver automatically.

```powershell
mvn test
```

Run one feature by tag:

```powershell
mvn test "-Dcucumber.filter.tags=@manager"
```

| Property | Env var | Default |
|---|---|---|
| `browser` | `BROWSER` | `chrome` (`edge`, `firefox`) |
| `headless` | `HEADLESS` | `true` |
| `base.url` | `BASE_URL` | `https://www.globalsqa.com/angularJs-protractor/BankingProject` |
| `cucumber.filter.tags` | | all scenarios |

```powershell
mvn test "-Dbrowser=edge" "-Dheadless=false"
```

Reports: `target/cucumber-reports/cucumber.html` (failed scenarios include a
screenshot) and `target/cucumber-reports/cucumber.json`.

## Continuous integration

`.github/workflows/ui-tests.yml` runs the suite headless on Chrome for every push and pull request to `main` and uploads the Cucumber report.

## Layout

```
pom.xml
src/main/java/com/xyzbank/
  config/ConfigReader.java          settings with property/env overrides
  driver/DriverFactory.java         thread-safe WebDriver per scenario
  pages/                            BasePage, LoginPage, CustomerLoginPage, AccountPage,
                                    TransactionsPage, ManagerPage, CustomersPage
src/test/java/com/xyzbank/bdd/
  runners/TestRunner.java           Cucumber + TestNG entry point, report plugins
  hooks/Hooks.java                  browser per scenario, screenshot on failure
  context/ScenarioContext.java      state shared between steps
  steps/                            LoginSteps, AccountSteps, ManagerSteps
src/test/resources/
  features/                         customer_login, account_transactions, manager, end_to_end
  config.properties
```
