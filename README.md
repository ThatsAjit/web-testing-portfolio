# Web Testing Portfolio

[![UI tests](https://github.com/ThatsAjit/web-testing-portfolio/actions/workflows/ui-tests.yml/badge.svg)](https://github.com/ThatsAjit/web-testing-portfolio/actions/workflows/ui-tests.yml)

All sixteen web UI automation frameworks of the portfolio in one repository: two frameworks
(Selenium + Java with Cucumber, Playwright + C# with Reqnroll) across eight business domains. Every
framework is BDD (Gherkin features, Page Objects, per-scenario context injection) and runs headless
Chrome / Chromium against a public demo site.

Each folder was merged from its own repository with `git subtree`, so the full commit history of
every framework is in this repository and each one still builds on its own from its folder. The
standalone repositories stay published and are linked below. The API frameworks live in
[api-testing-portfolio](https://github.com/ThatsAjit/api-testing-portfolio); the project gallery is at
[thatsajit.github.io](https://thatsajit.github.io).

| Domain | Demo site | Selenium + Java (Cucumber) | Playwright + C# (Reqnroll) |
|---|---|---|---|
| E-commerce | demoblaze.com | [selenium-java/ecommerce](selenium-java/ecommerce) · [repo](https://github.com/ThatsAjit/ecommerce-selenium-java) | [playwright-dotnet/ecommerce](playwright-dotnet/ecommerce) · [repo](https://github.com/ThatsAjit/ecommerce-playwright-dotnet) |
| Banking | XYZ Bank | [selenium-java/banking](selenium-java/banking) · [repo](https://github.com/ThatsAjit/banking-selenium-java) | [playwright-dotnet/banking](playwright-dotnet/banking) · [repo](https://github.com/ThatsAjit/banking-playwright-dotnet) |
| Healthcare | CURA Healthcare | [selenium-java/health](selenium-java/health) · [repo](https://github.com/ThatsAjit/health-selenium-java) | [playwright-dotnet/health](playwright-dotnet/health) · [repo](https://github.com/ThatsAjit/health-playwright-dotnet) |
| Logistics | BlazeDemo | [selenium-java/logistics](selenium-java/logistics) · [repo](https://github.com/ThatsAjit/logistics-selenium-java) | [playwright-dotnet/logistics](playwright-dotnet/logistics) · [repo](https://github.com/ThatsAjit/logistics-playwright-dotnet) |
| Insurance | Tricentis vehicle insurance | [selenium-java/insurance](selenium-java/insurance) · [repo](https://github.com/ThatsAjit/insurance-selenium-java) | [playwright-dotnet/insurance](playwright-dotnet/insurance) · [repo](https://github.com/ThatsAjit/insurance-playwright-dotnet) |
| Enterprise / CRM | OrangeHRM | [selenium-java/enterprise](selenium-java/enterprise) · [repo](https://github.com/ThatsAjit/enterprise-selenium-java) | [playwright-dotnet/enterprise](playwright-dotnet/enterprise) · [repo](https://github.com/ThatsAjit/enterprise-playwright-dotnet) |
| Mobile services | OpenCart (phone emulation) | [selenium-java/mobile](selenium-java/mobile) · [repo](https://github.com/ThatsAjit/mobile-selenium-java) | [playwright-dotnet/mobile](playwright-dotnet/mobile) · [repo](https://github.com/ThatsAjit/mobile-playwright-dotnet) |
| Reservation systems | Restful Booker | [selenium-java/reservation](selenium-java/reservation) · [repo](https://github.com/ThatsAjit/reservation-selenium-java) | [playwright-dotnet/reservation](playwright-dotnet/reservation) · [repo](https://github.com/ThatsAjit/reservation-playwright-dotnet) |

Each folder has its own README with the scenario list, settings and layout.

## Running one framework

Selenium + Java (JDK 17, Maven 3.9, Chrome):

```powershell
cd selenium-java/banking; mvn test "-Dheadless=true"
```

Playwright + C# (.NET 8):

```powershell
cd playwright-dotnet/banking; dotnet build; pwsh bin/Debug/net8.0/playwright.ps1 install chromium; dotnet test
```

## Continuous integration

`.github/workflows/ui-tests.yml` works out which framework folders a push or pull request touched and
runs only those (all of them on a manual run, or when the workflow itself changes), as a matrix of
one job per framework with the reports uploaded as artifacts. The `.github` folders inside the
framework folders are the workflows of the standalone repositories; GitHub only runs the root one.

## Keeping the folders in sync with the standalone repositories

Pull a framework's latest commits into its folder:

```powershell
git subtree pull --prefix=selenium-java/banking https://github.com/ThatsAjit/banking-selenium-java.git main
```

Push a change made here back to the standalone repository:

```powershell
git subtree push --prefix=selenium-java/banking https://github.com/ThatsAjit/banking-selenium-java.git main
```
