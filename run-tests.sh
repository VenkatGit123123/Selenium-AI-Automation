#!/bin/sh
set -eu

JAVA_HOME="${JAVA_HOME:-}"
if [ ! -x "$JAVA_HOME/bin/java" ]; then
  JAVA_HOME="$(/usr/libexec/java_home -v 25)"
fi
MAVEN_HOME="${MAVEN_HOME:-}"
if [ ! -x "$MAVEN_HOME/bin/mvn" ]; then
  MAVEN_HOME="$HOME/.maven/maven-3.9.15"
fi
export JAVA_HOME
export PATH="$JAVA_HOME/bin:$MAVEN_HOME/bin:$PATH"
BROWSERS="${BROWSERS:-chrome,firefox,safari}"
TEST_ENV="${TEST_ENV:-local}"

if [ ! -x "$JAVA_HOME/bin/java" ]; then
  printf 'Java not found at %s\n' "$JAVA_HOME" >&2
  exit 1
fi

if [ ! -x "$MAVEN_HOME/bin/mvn" ]; then
  printf 'Maven not found at %s/bin/mvn\n' "$MAVEN_HOME" >&2
  exit 1
fi

case "$TEST_ENV" in
  local|dev|qa|uat|prod) ;;
  *)
    printf 'Unsupported TEST_ENV: %s (choose local, dev, qa, uat, or prod)\n' "$TEST_ENV" >&2
    exit 2
    ;;
esac

BROWSER_LIST=$(printf '%s' "$BROWSERS" | tr ',' ' ')
FIRST_BROWSER=true
for browser in $BROWSER_LIST; do
  case "$browser" in
    chrome|firefox|edge|safari) ;;
    *)
      printf 'Unsupported browser: %s (choose chrome, firefox, edge, or safari)\n' "$browser" >&2
      exit 2
      ;;
  esac

  printf '\nRunning Selenium suite on %s\n' "$browser"
  if [ "$FIRST_BROWSER" = true ]; then
    mvn clean test "-Dbrowser=$browser" "-Dtest.environment=$TEST_ENV"
    FIRST_BROWSER=false
  else
    mvn test "-Dbrowser=$browser" "-Dtest.environment=$TEST_ENV"
  fi
done

if [ "$FIRST_BROWSER" = true ]; then
  printf 'No browsers selected. Set BROWSERS to a comma-separated browser list.\n' >&2
  exit 2
fi

mvn allure:report "-Dtest.environment=$TEST_ENV"

printf '\nEnvironment: %s\nAllure report: target/site/allure-maven-plugin/index.html\n' "$TEST_ENV"