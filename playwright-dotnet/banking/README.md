# XYZ Bank UI Automation (Playwright + C#, Reqnroll BDD)

Playwright / Reqnroll / NUnit framework on .NET 8 for the public XYZ Bank practice app:
[globalsqa.com/angularJs-protractor/BankingProject](https://www.globalsqa.com/angularJs-protractor/BankingProject/#/login).
Customers log in by picking a name (no password), so every flow is covered:
customer login, account switching, deposit, withdrawal, transaction history,
and the Bank Manager pages (add customer, open account, customers list with search and delete).

Scenarios are written in Gherkin under `Features/`. Step definitions drive Page
Objects, and a per-scenario `ScenarioState` (Reqnroll context injection) carries
state between steps. Reqnroll is the open-source successor of SpecFlow with the
same bindings and project model.

One browser is launched per test run and every scenario gets its own browser
context. The app keeps all of its data in localStorage, so each scenario sees the
five seed customers with zero balances.

A matching Selenium + Java (Cucumber BDD) framework lives in the separate `banking-selenium-java` repository.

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

Requirements: .NET 8 SDK (or newer) and PowerShell 7 for the browser install.

```powershell
dotnet build
```

```powershell
pwsh bin/Debug/net8.0/playwright.ps1 install chromium
```

```powershell
dotnet test
```

Run one feature by tag (Reqnroll maps tags to NUnit categories):

```powershell
dotnet test --filter "TestCategory=manager"
```

| Setting | Env var | Default (appsettings.json) |
|---|---|---|
| Browser | `BROWSER` | `chromium` (`firefox`, `webkit`, or a channel such as `chrome`, `msedge`) |
| Headless | `HEADLESS` | `true` |
| Base URL | `BASE_URL` | the XYZ Bank URL above |
| Traces | `PW_TRACE` | `retain-on-failure` (`on`, `off`) |

```powershell
$env:BROWSER="msedge"; $env:HEADLESS="false"; dotnet test
```

Artifacts land next to the test assembly: `bin/Debug/net8.0/test-artifacts/traces/*.zip`
(open with `pwsh bin/Debug/net8.0/playwright.ps1 show-trace <file>`) and
`bin/Debug/net8.0/test-artifacts/screenshots/`. TRX results go to `TestResults/`
when `--logger trx` is passed.

## Continuous integration

`.github/workflows/ui-tests.yml` builds, installs Chromium and runs the scenarios headless for every push and pull request to `main`, then uploads results and traces.

## Layout

```
XyzBankTests.csproj
appsettings.json
reqnroll.json
GlobalUsings.cs
Features/                  customer_login, account_transactions, manager, end_to_end
Steps/                     LoginSteps, AccountSteps, ManagerSteps
Support/Hooks.cs           browser per run, context per scenario, trace + screenshot on failure
Support/ScenarioState.cs   state shared between steps, alert capture
Support/TestConfig.cs      settings with env overrides
Pages/                     BasePage, LoginPage, CustomerLoginPage, AccountPage,
                           TransactionsPage, ManagerPage, CustomersPage
```
