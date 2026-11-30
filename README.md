# XYZ Bank UI Automation (Playwright + C#)

Playwright / NUnit framework on .NET 8 for the public XYZ Bank practice app:
[globalsqa.com/angularJs-protractor/BankingProject](https://www.globalsqa.com/angularJs-protractor/BankingProject/#/login).
Customers log in by picking a name (no password), so every flow is covered:
customer login, account switching, deposit, withdrawal, transaction history,
and the Bank Manager pages (add customer, open account, customers list with search and delete).

The app keeps all of its data in browser localStorage. Every test runs in a fresh
browser context, so each test sees the five seed customers with zero balances.

A matching Selenium + Java framework lives in the separate `banking-selenium-java` repository.

Known app quirk: the Transactions page filters rows by a date range whose input
min/max are truncated to whole seconds. If two transactions, or the last
transaction and the moment the list is opened, fall in the same wall-clock
second, the range input fails validation and the list renders empty.
`AccountPage` waits for a new second before submitting a transaction and before
opening the list, so tests stay deterministic.

## Test cases (17)

| Class | Test | Checks |
|---|---|---|
| CustomerLoginTests | CustomerDropdownListsSeedCustomers | Five seed names in order |
| CustomerLoginTests | CustomerLoginShowsAccountSummary | Welcome name, account 1004, balance 0, Dollar, URL #/account |
| CustomerLoginTests | CustomerCanSwitchAccounts | Accounts 1004/1005/1006; selecting 1005 shows Pound |
| CustomerLoginTests | LogoutReturnsToCustomerLogin | Dropdown shown again at #/customer |
| AccountTransactionTests | DepositIncreasesBalance | "Deposit Successful", balance 500 |
| AccountTransactionTests | WithdrawalDecreasesBalance | "Transaction successful", 500 - 200 = 300 |
| AccountTransactionTests | WithdrawalOverBalanceIsRejected | Failure message, balance unchanged |
| AccountTransactionTests | TransactionsListShowsCreditAndDebit | Rows 500 Credit then 200 Debit |
| AccountTransactionTests | ResetClearsTransactions | Reset empties the table |
| AccountTransactionTests | BalancesAreTrackedPerAccount | Deposit on 1004 does not touch 1005 |
| ManagerCustomerTests | AddCustomerShowsSuccessAlert | "Customer added successfully with customer id :6" |
| ManagerCustomerTests | AddDuplicateCustomerIsRejected | "Please check the details. Customer may be duplicate." |
| ManagerCustomerTests | OpenAccountShowsNewAccountNumber | "Account created successfully with account Number :1016" |
| ManagerCustomerTests | CustomersListShowsSeedCustomers | 5 rows incl. Harry Potter E725JB 1004 1005 1006 |
| ManagerCustomerTests | SearchFiltersCustomers | "Harry" leaves one row |
| ManagerCustomerTests | DeleteCustomerRemovesRow | 4 rows, Harry Potter gone |
| EndToEndTests | NewCustomerCanTransactAfterAccountIsOpened | Manager adds Jane Doe + Rupee account 1016; she logs in, deposits 1000, sees the credit |

## Running

Requirements: .NET 8 SDK (or newer) and PowerShell 7 for the browser install.

```powershell
dotnet build
```

```powershell
pwsh bin/Debug/net8.0/playwright.ps1 install chromium
```

```powershell
dotnet test --settings playwright.runsettings
```

| Setting | Where | Default |
|---|---|---|
| Browser | `playwright.runsettings` `<BrowserName>` or `-- Playwright.BrowserName=firefox` | `chromium` |
| Headless | `-- Playwright.LaunchOptions.Headless=false` | `true` |
| Use installed Edge/Chrome | `-- Playwright.LaunchOptions.Channel=msedge` | bundled Chromium |
| Base URL | `BASE_URL` env var or `appsettings.json` | the XYZ Bank URL above |
| Traces | `PW_TRACE` env var: `retain-on-failure`, `on`, `off` | `retain-on-failure` |

Artifacts land next to the test assembly: `bin/Debug/net8.0/test-artifacts/traces/*.zip`
(open with `pwsh bin/Debug/net8.0/playwright.ps1 show-trace <file>`) and
`bin/Debug/net8.0/test-artifacts/screenshots/`. TRX results go to `TestResults/`.

## Continuous integration

`.github/workflows/ui-tests.yml` builds, installs Chromium and runs the suite headless for every push and pull request to `main`, then uploads results and traces.

## Layout

```
XyzBankTests.csproj
appsettings.json
playwright.runsettings
GlobalUsings.cs
Support/TestConfig.cs      settings with env overrides
Support/BaseTest.cs        fresh context, alert capture, trace + screenshot on failure, login helpers
Pages/                     BasePage, LoginPage, CustomerLoginPage, AccountPage,
                           TransactionsPage, ManagerPage, CustomersPage
Tests/                     4 test classes
```
