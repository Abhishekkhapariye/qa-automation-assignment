# Java Playwright QA Automation

Java 17 test framework using Playwright and TestNG. UI tests cover Sauce Demo login, sorting, cart persistence/removal, and checkout; API tests cover the Restful Booker booking lifecycle.

## Run

Prerequisites: JDK 17+, Maven 3.8+, network access.

Install the browser binaries through Playwright's Java CLI after resolving Maven dependencies:

```powershell
mvn -q dependency:build-classpath -Dmdep.outputFile=classpath.txt
java -cp "target\test-classes;target\classes;$(Get-Content classpath.txt)" com.microsoft.playwright.CLI install chromium
mvn clean test
```

Run only a group:

```powershell
mvn test -Dgroups=smoke
mvn test -Dgroups=regression
mvn test -Dgroups=legacy
```

Select browser and headed mode:

```powershell
mvn test -Dbrowser=firefox
mvn test -Dheadless=false
```

The browser must be installed before running UI tests. `testng.xml` runs the smoke, regression, and corrected legacy groups in parallel classes.

## Structure

```text
src/test/java/org/example/domainname/
  api/          Restful Booker API lifecycle tests
  config/       Playwright/TestNG setup and teardown
  data/         Test accounts
  pages/        Login, inventory, cart, and checkout page objects
  tests/        UI and corrected legacy tests
testng.xml
pom.xml
```

## Legacy test corrections

The provided unreliable-test patterns are corrected in `CorrectedLegacyTests`: each test has its own browser and user state, all browser actions are awaited, fixed sleeps/shared counters are avoided, cart tests inspect real items, and sorting compares the price sequence against an ordered copy.

## Notes

- API and UI tests rely on the public Sauce Demo and Restful Booker services and may require internet access.
- Checkout assertions use Sauce Demo's current Sauce Labs Backpack price and tax.
- No exploratory defect is reported without a reproducible observation.
- AI assistance was used to scaffold this framework.
