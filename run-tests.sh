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

if [ ! -x "$JAVA_HOME/bin/java" ]; then
  printf 'Java not found at %s\n' "$JAVA_HOME" >&2
  exit 1
fi

if [ ! -x "$MAVEN_HOME/bin/mvn" ]; then
  printf 'Maven not found at %s/bin/mvn\n' "$MAVEN_HOME" >&2
  exit 1
fi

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
    mvn clean test "-Dbrowser=$browser"
    FIRST_BROWSER=false
  else
    mvn test "-Dbrowser=$browser"
  fi
done

if [ "$FIRST_BROWSER" = true ]; then
  printf 'No browsers selected. Set BROWSERS to a comma-separated browser list.\n' >&2
  exit 2
fi

mvn allure:report

printf '\nAllure report: target/site/allure-maven-plugin/index.html\n'