# Selenium Commands

Run these commands from the `Selenium-Test-Automation` project directory.

## Run the Full Browser Matrix

Runs Chrome, Firefox, and Safari, then generates the Allure HTML report:

```sh
./run-tests.sh
```

## Select Browsers

Set `BROWSERS` to a comma-separated list. Edge is available as an opt-in browser:

```sh
BROWSERS=chrome ./run-tests.sh
BROWSERS=firefox ./run-tests.sh
BROWSERS=safari ./run-tests.sh
BROWSERS=edge ./run-tests.sh
BROWSERS=chrome,firefox ./run-tests.sh
```

## Select Target Environment

`local` is the default profile. The `dev`, `qa`, `uat`, and `prod` profiles currently use the same public Sauce Demo practice URL and account; selecting one changes the run label, not the target host:

```sh
TEST_ENV=dev ./run-tests.sh
TEST_ENV=qa ./run-tests.sh
TEST_ENV=uat ./run-tests.sh
TEST_ENV=prod ./run-tests.sh
```

Before pointing a profile to a real deployment, replace its URL and account with approved environment-specific values. Do not use the current `prod` profile as a real production test; it still points to Sauce Demo.

Safari requires macOS Safari's **Allow Remote Automation** setting and opens a visible browser window. The current environment's latest Safari run had a session-start timeout, so Safari may need that setting checked before it runs reliably. Edge requires network access to let WebDriverManager retrieve EdgeDriver unless a driver is already configured.

## Run Maven Directly

The project runner configures Java 25 and Maven for this machine automatically. To invoke Maven directly, set the paths first:

```sh
export JAVA_HOME="$(/usr/libexec/java_home -v 25)"
export PATH="$JAVA_HOME/bin:$HOME/.maven/maven-3.9.15/bin:$PATH"
```

Run the full suite in one browser:

```sh
mvn clean test -Dbrowser=chrome -Dtest.environment=qa
mvn clean test -Dbrowser=firefox -Dtest.environment=qa
mvn clean test -Dbrowser=safari -Dtest.environment=qa
mvn clean test -Dbrowser=edge -Dtest.environment=qa
```

Run only the test compilation:

```sh
mvn test-compile
```

## Run the Suite in Docker

The Docker runner builds the Selenium image, runs the full TestNG suite, and writes test logs and reports to `docker-output/`. Chrome is the default browser:

```sh
./run-tests-docker.sh
```

Select an environment profile with `TEST_ENV`:

```sh
TEST_ENV=qa ./run-tests-docker.sh
```

Select Firefox with `BROWSER`:

```sh
BROWSER=firefox TEST_ENV=qa ./run-tests-docker.sh
```

Select a test suite with `TEST_SUITE`:

```sh
TEST_SUITE=login ./run-tests-docker.sh
TEST_SUITE=cross-site ./run-tests-docker.sh
TEST_SUITE=all ./run-tests-docker.sh
```

The current profiles all use the Sauce Demo practice site. The Docker image supports Chrome and Firefox; the regular `run-tests.sh` runner remains available for the local browser matrix.

The Allure report is written to `docker-output/target/allure-report/index.html`.

## Jenkins Build Parameters

The Jenkins Pipeline job exposes `OS` (`linux`, `windows`, or `macos`), `BROWSER` (`chrome` or `firefox`), `TEST_ENV`, and `TEST_SUITE` (`all`, `login`, or `cross-site`) under **Build with Parameters**. The Jenkins nodes must have matching OS labels and run the tests natively. Each node needs Java 25, Maven 3.9+, Node.js/npm, and the selected browser.

## Allure Report

After tests have generated results, generate the HTML report:

```sh
mvn allure:report
```

Open the main report at `target/site/allure-maven-plugin/index.html` or the charts dashboard at `target/site/allure-maven-plugin/dashboard/index.html`. To generate and open a temporary local report server instead:

```sh
mvn allure:serve
```

Allure raw results are stored in `target/allure-results/`.

The report groups cross-site checks by site and browser, shows named navigation/content checks, and includes run metadata plus categorized failures.

## Edge Driver

Selenium Manager resolves a driver matching the installed Edge version. If the agent has no internet access, install a matching EdgeDriver and point to it explicitly:

```sh
EDGEDRIVER="/path/to/msedgedriver" BROWSERS=edge ./run-tests.sh
```
