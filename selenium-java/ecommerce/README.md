# E-commerce UI Automation (Selenium + Java, Cucumber BDD)

Selenium 4 / Cucumber-JVM / TestNG framework for the public demo store
[demoblaze.com](https://www.demoblaze.com): catalog, category filter, pagination,
product details, cart and checkout. No login flows are covered.

Scenarios are written in Gherkin under `src/test/resources/features`. Step
definitions drive Page Objects, and a per-scenario `ScenarioContext` (injected by
PicoContainer) carries state between steps.

Every scenario starts a fresh browser. The store keys its cart on a per-session
cookie, so each scenario starts with an empty cart.

A matching Playwright + C# (Reqnroll BDD) framework lives in the separate `ecommerce-playwright-dotnet` repository.

Known app quirk: the store's Previous button is off by one (after Next then
Previous the page starts at the second product, not the first), so the pagination
scenario only asserts that Previous moves away from the second page.

## Features and scenarios (14)

| Feature (tag) | Scenario |
|---|---|
| catalog (`@catalog`) | Catalog loads with a page of products |
| catalog | Filtering by category shows only that category (Laptops, Monitors) |
| catalog | Filtering by Phones shows only phones |
| catalog | Next and Previous move between catalog pages |
| product (`@product`) | Product page shows the same name and price as the catalog card |
| product | Adding a product shows a confirmation alert |
| cart (`@cart`) | A product added from its detail page appears in the cart |
| cart | Cart total is the sum of all items added |
| cart | Deleting an item removes it and updates the total |
| cart | A fresh session has an empty cart |
| checkout (`@checkout`) | Place Order modal shows the cart total |
| checkout | Completing the order form shows a purchase confirmation |
| checkout | Purchase without name and card is rejected |

## Running

Requirements: JDK 17 or newer, Maven 3.9, Chrome (default), Edge or Firefox.
Selenium Manager downloads the matching driver automatically.

```powershell
mvn test
```

Run one feature by tag:

```powershell
mvn test "-Dcucumber.filter.tags=@cart"
```

| Property | Env var | Default |
|---|---|---|
| `browser` | `BROWSER` | `chrome` (`edge`, `firefox`) |
| `headless` | `HEADLESS` | `true` |
| `base.url` | `BASE_URL` | `https://www.demoblaze.com` |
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
src/main/java/com/ecommerce/
  config/ConfigReader.java          settings with property/env overrides
  driver/DriverFactory.java         thread-safe WebDriver per scenario
  pages/                            BasePage, HomePage, ProductPage, CartPage
src/test/java/com/ecommerce/bdd/
  runners/TestRunner.java           Cucumber + TestNG entry point, report plugins
  hooks/Hooks.java                  browser per scenario, screenshot on failure
  context/ScenarioContext.java      state shared between steps
  steps/                            CatalogSteps, ProductSteps, CartSteps, CheckoutSteps
src/test/resources/
  features/                         catalog, product, cart, checkout .feature files
  config.properties
```
