# E-commerce UI Automation (Selenium + Java)

Selenium 4 / TestNG framework for the public demo store
[demoblaze.com](https://www.demoblaze.com): catalog, category filter, pagination,
product details, cart and checkout. No login flows are covered.

Every test starts a fresh browser. The store keys its cart on a per-session
cookie, so each test starts with an empty cart.

A matching Playwright + C# framework lives in the separate `ecommerce-playwright-dotnet` repository.

Known app quirk: the store's Previous button is off by one (after Next then
Previous the page starts at the second product, not the first), so the pagination
test only asserts that Previous moves away from the second page.

## Test cases (14)

| Class | Test | Checks |
|---|---|---|
| HomePageTests | catalogLoadsWithProducts | 9 products per page, every one has a name and a `$NNN` price |
| HomePageTests | laptopsCategoryFiltersCatalog | Laptops shows 6 items, no phones |
| HomePageTests | monitorsCategoryFiltersCatalog | Monitors shows exactly the 2 monitor products |
| HomePageTests | phonesCategoryFiltersCatalog | Phones shows 7 items, no laptops |
| HomePageTests | paginationNavigatesPages | Next shows a different page, Previous leaves it again |
| ProductPageTests | productDetailsMatchCatalog | Name and price on the detail page match the catalog card |
| ProductPageTests | addToCartShowsConfirmation | "Product added" alert |
| CartTests | addedProductAppearsInCart | Row name, row price and total match the product |
| CartTests | cartTotalIsSumOfItems | Total equals the sum of two items |
| CartTests | deleteItemUpdatesCart | Deleting one of two items leaves the other and its price as the total |
| CartTests | newSessionHasEmptyCart | Fresh browser session starts with an empty cart |
| CheckoutTests | orderModalShowsTotal | Place Order modal shows the cart total |
| CheckoutTests | successfulPurchaseShowsConfirmation | "Thank you for your purchase!" with amount, name and card |
| CheckoutTests | purchaseWithoutRequiredFieldsIsRejected | "Please fill out Name and Creditcard." alert |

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
| `base.url` | `BASE_URL` | `https://www.demoblaze.com` |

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
src/main/java/com/ecommerce/
  config/ConfigReader.java        settings with property/env overrides
  driver/DriverFactory.java       thread-safe WebDriver per test
  pages/                          BasePage, HomePage, ProductPage, CartPage
  utils/                          ExtentManager, ScreenshotUtil
src/test/java/com/ecommerce/
  listeners/TestListener.java     Extent report + screenshot on failure
  tests/                          BaseTest + 4 test classes
src/test/resources/config.properties
```
