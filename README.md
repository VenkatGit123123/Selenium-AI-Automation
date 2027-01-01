# Selenium Java Test Automation Framework

A Maven-based Selenium 4.54 framework using TestNG, Page Object Model, WebDriverManager, Log4j2, Docker, and Jenkins.

Java 25 LTS is required to build and run the test suite. Maven 3.9 or newer is recommended.

## Run tests

See [SELENIUM_COMMANDS.md](SELENIUM_COMMANDS.md) for copy-paste commands for browser selection, Maven, and Allure.

```bash
./run-tests.sh
```

To run the Chrome suite in Docker and keep the Surefire and Allure reports on your machine:

```bash
./run-tests-docker.sh
```

Choose a profile with `TEST_ENV`; the current profiles all point to the same Sauce Demo practice site:

```bash
TEST_ENV=qa ./run-tests-docker.sh
```

Docker output is written under `docker-output/`; the Allure report is at `docker-output/target/allure-report/index.html`. Firefox is also available with `BROWSER=firefox`.

The runner executes Chrome, Firefox, and Safari by default, then generates the Allure report. Edge remains available as an opt-in browser. Select a subset with `BROWSERS`:

```bash
BROWSERS=chrome,firefox ./run-tests.sh
BROWSERS=edge ./run-tests.sh
BROWSERS=safari ./run-tests.sh
```

## Target environments

Choose `local`, `dev`, `qa`, `uat`, or `prod` with `TEST_ENV`. For now, every profile uses the same public Sauce Demo practice URL and account from `config.properties`; the selected name is used for reporting and pipeline organization only. These are not connections to separate company environments. Replace the profile values with approved deployment URLs and credentials before using them against real Dev/QA/UAT/Prod systems.

```bash
TEST_ENV=qa ./run-tests.sh
TEST_ENV=uat BROWSERS=chrome ./run-tests.sh
TEST_ENV=prod BROWSERS=chrome ./run-tests.sh
```

The current suite performs login and page-load checks against Sauce Demo. Do not select `prod` expecting a real production target until its profile is changed to the approved production URL and safe test account. Jenkins exposes `TEST_ENV` as a build parameter; all current choices use the shared demo target.

To run one browser directly, use `mvn clean test -Dbrowser=chrome` (replace `chrome` with `firefox`, `edge`, or `safari`). WebDriverManager resolves Chrome/Firefox drivers; Selenium Manager resolves EdgeDriver and matches it to the installed Edge version. To use a preinstalled Edge driver, set `EDGEDRIVER` to its executable path. Safari uses macOS's built-in `safaridriver`; enable **Allow Remote Automation** in Safari > Settings > Advanced > Show features for web developers, then select Safari's Develop menu > Allow Remote Automation. Safari runs with a visible browser window; it does not support this project's headless option.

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

## Jenkins

Create a Pipeline job using **Pipeline script from SCM**, select Git, enter this GitHub repository URL, choose branch `main`, and set the script path to `Jenkinsfile`. Add GitHub credentials in Jenkins if the repository is private. For builds on each push, configure the GitHub webhook to point to `https://<your-jenkins-host>/github-webhook/` and enable the GitHub hook trigger on the Jenkins job. The Jenkins `TEST_ENV` parameter defaults to `local`; currently all environment choices point to the same Sauce Demo practice site. Configure real environment-specific profiles before treating Dev/QA/UAT/Prod selections as separate deployments.

The Jenkins agent needs Docker and outbound internet access. Chrome and Firefox run inside the Docker image; Edge and Safari run natively on a macOS Jenkins agent with Java 25, Maven, and the selected browser installed. In **Build with Parameters**, select `BROWSER` (`chrome`, `firefox`, `edge`, or `safari`), `TEST_ENV`, and `TEST_SUITE` (`all`, `login`, or `cross-site`). Safari also requires **Allow Remote Automation** in Safari's Develop menu and runs with a visible window. The cross-site tests visit public practice websites. Jenkins publishes Surefire JUnit results and archives Allure JSON and generated HTML report artifacts. Builds stop after 30 minutes.

## GitHub Actions

The Selenium workflow runs on pushes and pull requests that change the workflow, Maven project, or test sources. You can also start it manually from the **Actions** tab and select an OS, browser (`chrome`, `firefox`, `edge`, or `safari`), environment profile, and the `login`, `cross-site`, or `all` suite. Edge requires `windows-latest`; Safari requires `macos-latest` and the workflow enables Safari remote automation. Safari runs visibly. The workflow runs directly on the selected GitHub-hosted runner and uploads Surefire results, logs, and the Allure HTML report as a seven-day artifact. Push and pull request runs default to Ubuntu, Chrome, and all tests.

## Structure

- `src/main/java/com/automation/base` - WebDriver and test lifecycle
- `src/main/java/com/automation/config` - configuration reader
- `src/main/java/com/automation/pages` - Page Objects
- `src/test/java/com/automation/tests` - TestNG tests
- `src/test/resources/testng.xml` - TestNG suite
