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

Safari requires macOS Safari's **Allow Remote Automation** setting and opens a visible browser window. The current environment's latest Safari run had a session-start timeout, so Safari may need that setting checked before it runs reliably. Edge requires network access to let WebDriverManager retrieve EdgeDriver unless a driver is already configured.

## Run Maven Directly

The project runner configures Java 25 and Maven for this machine automatically. To invoke Maven directly, set the paths first:

```sh
export JAVA_HOME="$(/usr/libexec/java_home -v 25)"
export PATH="$JAVA_HOME/bin:$HOME/.maven/maven-3.9.15/bin:$PATH"
```

Run the full suite in one browser:

```sh
mvn clean test -Dbrowser=chrome
mvn clean test -Dbrowser=firefox
mvn clean test -Dbrowser=safari
mvn clean test -Dbrowser=edge
```

Run only the test compilation:

```sh
mvn test-compile
```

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
