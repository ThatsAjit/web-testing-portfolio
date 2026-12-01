# Mobile Web Store UI Automation (Playwright + C#, Reqnroll BDD, device emulation)

Playwright / Reqnroll / NUnit framework on .NET 8 that drives the responsive OpenCart demo store
[tutorialsninja.com/demo](https://tutorialsninja.com/demo/) **as a phone**: every scenario's
browser context is created from a Playwright device descriptor (Pixel 5 by default), which sets the
viewport, device scale factor, touch support and a mobile user agent, so the store serves its mobile
layout (hamburger menu, stacked header). Covers the mobile navigation, search, the Phones & PDAs
catalog, product and cart, and customer registration and login.

Scenarios are written in Gherkin under `Features/`. Step definitions drive Page Objects that share a
`StorePage` base for the responsive header, and a per-scenario `ScenarioState` (Reqnroll context
injection) carries state. Reqnroll is the open-source successor of SpecFlow with the same bindings
and project model. One browser is launched per test run and every scenario gets its own context.

A matching Selenium + Java (Cucumber BDD) framework lives in the separate `mobile-selenium-java` repository.

Notes:

- The default device is Pixel 5 (an Android Chrome descriptor). iPhone descriptors carry a Safari
  user agent and are meant for WebKit; under Chromium that user agent made the store's add-to-cart
  script do nothing, so pick an Android descriptor when running on Chromium, or run WebKit
  (`BROWSER=webkit`) with an iPhone descriptor.
- The demo is a shared store: registration uses a unique e-mail per run, and the suite never relies
  on a wrong-password login because the demo locks accounts after repeated failures.

## Features and scenarios (11)

| Feature (tag) | Scenario |
|---|---|
| navigation (`@navigation`) | The store opens in a phone viewport with a collapsed menu |
| navigation | Opening the menu shows the categories |
| navigation | Navigating to Phones & PDAs lists the phones |
| search (`@search`) | Searching finds matching products |
| search | Searching for an unknown term finds nothing |
| product (`@product`) | Product page shows the name and price |
| product | Adding the product shows a success message and updates the cart total |
| product | Cart page shows the item and updates the total when the quantity changes |
| product | Removing the item empties the cart |
| account (`@account`) | Registering a new account, logging out and logging back in |
| account | Registration requires the mandatory fields and the privacy policy |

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
dotnet test --filter "TestCategory=product"
```

| Setting | Env var | Default (appsettings.json) |
|---|---|---|
| Device | `DEVICE` | `Pixel 5` (any Playwright device descriptor name) |
| Browser | `BROWSER` | `chromium` (`firefox`, `webkit`, or a channel such as `chrome`, `msedge`) |
| Headless | `HEADLESS` | `true` |
| Base URL | `BASE_URL` | `https://tutorialsninja.com/demo` |
| Traces | `PW_TRACE` | `retain-on-failure` (`on`, `off`) |

Artifacts land next to the test assembly: `bin/Debug/net8.0/test-artifacts/traces/*.zip`
(open with `pwsh bin/Debug/net8.0/playwright.ps1 show-trace <file>`) and
`bin/Debug/net8.0/test-artifacts/screenshots/` (phone-sized full-page screenshots).

## Continuous integration

`.github/workflows/ui-tests.yml` builds, installs Chromium and runs the scenarios headless with device emulation for every push and pull request to `main`, then uploads results and traces.

## Layout

```
MobileStoreTests.csproj
appsettings.json
reqnroll.json
GlobalUsings.cs
Features/                  navigation, search, product, account
Steps/                     NavigationSteps, CartSteps, AccountSteps
Support/Hooks.cs           browser per run, device-emulating context per scenario, trace + screenshot on failure
Support/ScenarioState.cs   state shared between steps
Support/TestConfig.cs      settings with env overrides
Pages/                     BasePage, StorePage (responsive header), CategoryPage, SearchPage,
                           ProductPage, CartPage, AccountPages
```
