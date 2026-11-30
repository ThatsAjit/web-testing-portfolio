# XYZ Bank UI Automation (Selenium + Java)

Selenium 4 / TestNG framework for the public XYZ Bank practice app:
[globalsqa.com/angularJs-protractor/BankingProject](https://www.globalsqa.com/angularJs-protractor/BankingProject/#/login).
Customers log in by picking a name (no password), so every flow is covered:
customer login, account switching, deposit, withdrawal, transaction history,
and the Bank Manager pages (add customer, open account, customers list with search and delete).

The app keeps all of its data in browser localStorage. Every test starts a fresh
browser profile, so each test sees the five seed customers with zero balances.

A matching Playwright + C# framework lives in the separate `banking-playwright-dotnet` repository.

Known app quirk: the Transactions page filters rows by a date range whose input
min/max are truncated to whole seconds. If two transactions, or the last
transaction and the moment the list is opened, fall in the same wall-clock
second, the range input fails validation and the list renders empty.
`AccountPage` waits for a new second before submitting a transaction and before
opening the list, so tests stay deterministic.

## Test cases (17)

| Class | Test | Checks |
|---|---|---|
| CustomerLoginTests | customerDropdownListsSeedCustomers | Five seed names in order |
| CustomerLoginTests | customerLoginShowsAccountSummary | Welcome name, account 1004, balance 0, Dollar, URL #/account |
| CustomerLoginTests | customerCanSwitchAccounts | Accounts 1004/1005/1006; selecting 1005 shows Pound |
| CustomerLoginTests | logoutReturnsToCustomerLogin | Dropdown shown again at #/customer |
| AccountTransactionTests | depositIncreasesBalance | "Deposit Successful", balance 500 |
| AccountTransactionTests | withdrawalDecreasesBalance | "Transaction successful", 500 - 200 = 300 |
| AccountTransactionTests | withdrawalOverBalanceIsRejected | Failure message, balance unchanged |
| AccountTransactionTests | transactionsListShowsCreditAndDebit | Rows 500 Credit then 200 Debit |
| AccountTransactionTests | resetClearsTransactions | Reset empties the table |
| AccountTransactionTests | balancesAreTrackedPerAccount | Deposit on 1004 does not touch 1005 |
| ManagerCustomerTests | addCustomerShowsSuccessAlert | "Customer added successfully with customer id :6" |
| ManagerCustomerTests | addDuplicateCustomerIsRejected | "Please check the details. Customer may be duplicate." |
| ManagerCustomerTests | openAccountShowsNewAccountNumber | "Account created successfully with account Number :1016" |
| ManagerCustomerTests | customersListShowsSeedCustomers | 5 rows incl. Harry Potter E725JB 1004 1005 1006 |
| ManagerCustomerTests | searchFiltersCustomers | "Harry" leaves one row |
| ManagerCustomerTests | deleteCustomerRemovesRow | 4 rows, Harry Potter gone |
| EndToEndTests | newCustomerCanTransactAfterAccountIsOpened | Manager adds Jane Doe + Rupee account 1016; she logs in, deposits 1000, sees the credit |

## Running

Requirements: JDK 17 or newer, Maven 3.9, Chrome (default), Edge or Firefox.
Selenium Manager downloads the matching driver automatically.

```powershell
mvn test
```

| Property | Env var | Default |
|---|---|---|
| `browser` | `BROWSER` | `chrome` (`edge`, `firefox`) |
| `headless` | `HEADLESS` | `true` |
| `base.url` | `BASE_URL` | `https://www.globalsqa.com/angularJs-protractor/BankingProject` |

```powershell
mvn test "-Dbrowser=edge" "-Dheadless=false"
```

Reports: `target/extent-report/index.html`, `target/surefire-reports/`, failure screenshots in `target/screenshots/`.

## Continuous integration

`.github/workflows/ui-tests.yml` runs the suite headless on Chrome for every push and pull request to `main` and uploads the reports.

## Layout

```
pom.xml
testng.xml
src/main/java/com/xyzbank/
  config/ConfigReader.java        settings with property/env overrides
  driver/DriverFactory.java       thread-safe WebDriver per test
  pages/                          BasePage, LoginPage, CustomerLoginPage, AccountPage,
                                  TransactionsPage, ManagerPage, CustomersPage
  utils/                          ExtentManager, ScreenshotUtil
src/test/java/com/xyzbank/
  listeners/TestListener.java     Extent report + screenshot on failure
  tests/                          BaseTest + 4 test classes
src/test/resources/config.properties
```
