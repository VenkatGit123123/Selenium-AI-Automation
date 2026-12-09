# Selenium Java Test Automation Framework

A Maven-based Selenium 4 framework using TestNG, Page Object Model, WebDriverManager, Log4j2, Docker, and Jenkins.

Java 25 LTS is required to build and run the test suite. Maven 3.9 or newer is recommended.

## Run tests

See [SELENIUM_COMMANDS.md](SELENIUM_COMMANDS.md) for copy-paste commands for browser selection, Maven, and Allure.

```bash
./run-tests.sh
```

The runner executes Chrome, Firefox, and Safari by default, then generates the Allure report. Edge remains available as an opt-in browser. Select a subset with `BROWSERS`:

```bash
BROWSERS=chrome,firefox ./run-tests.sh
BROWSERS=edge ./run-tests.sh
BROWSERS=safari ./run-tests.sh
```

To run one browser directly, use `mvn clean test -Dbrowser=chrome` (replace `chrome` with `firefox`, `edge`, or `safari`). Install the selected browser locally; WebDriverManager resolves Chrome, Firefox, and Edge drivers. Safari uses macOS's built-in `safaridriver`; enable **Allow Remote Automation** in Safari > Settings > Advanced > Show features for web developers, then select Safari's Develop menu > Allow Remote Automation. Safari runs with a visible browser window; it does not support this project's headless option.

TestNG reports are generated in `target/surefire-reports/` and logs in `logs/`.

The TestNG suite also runs 100 cross-site browser smoke checks across The Internet, Software Testing Practice Pages, and DemoQA, in addition to the Sauce Demo login tests.
Those data-driven checks run in parallel with three worker threads for Chrome and Firefox, each using its own browser session. Safari serializes these cases through one session because SafariDriver is a native macOS driver.

## Allure reports

Run the suite to write Allure results, then generate or serve the HTML report:

```bash
mvn clean test
mvn allure:report
mvn allure:serve
```

The enhanced Allure report is at `target/site/allure-maven-plugin/index.html`; it opens the report overview with charts and timeline. A dedicated charts dashboard is at `target/site/allure-maven-plugin/dashboard/index.html`. Results are grouped by browser and site, include named test steps, show Java/framework metadata, and categorize common browser, network, and assertion failures. Raw results are written to `target/allure-results/`.

## Structure

- `src/main/java/com/automation/base` - WebDriver and test lifecycle
- `src/main/java/com/automation/config` - configuration reader
- `src/main/java/com/automation/pages` - Page Objects
- `src/test/java/com/automation/tests` - TestNG tests
- `src/test/resources/testng.xml` - TestNG suite
