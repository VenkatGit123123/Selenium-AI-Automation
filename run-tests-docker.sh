#!/bin/sh
set -eu

PROJECT_DIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
TEST_ENV=${TEST_ENV:-local}
BROWSER=${BROWSER:-chrome}
TEST_SUITE=${TEST_SUITE:-all}
DOCKER_IMAGE=${DOCKER_IMAGE:-selenium-test-automation:latest}
OUTPUT_DIR="$PROJECT_DIR/docker-output"

case "$TEST_ENV" in
  local|dev|qa|uat|prod) ;;
  *)
    printf 'Unsupported TEST_ENV: %s (choose local, dev, qa, uat, or prod)\n' "$TEST_ENV" >&2
    exit 2
    ;;
esac

case "$TEST_SUITE" in
  login) SUITE_ARGS='-Dgroups=login' ;;
  cross-site) SUITE_ARGS='-Dgroups=cross-site' ;;
  all) SUITE_ARGS='' ;;
  *)
    printf 'Unsupported TEST_SUITE: %s (choose login, cross-site, or all)\n' "$TEST_SUITE" >&2
    exit 2
    ;;
esac

case "$BROWSER" in
  chrome|firefox) ;;
  *)
    printf 'Unsupported BROWSER: %s (choose chrome or firefox)\n' "$BROWSER" >&2
    exit 2
    ;;
esac

mkdir -p "$OUTPUT_DIR/target" "$OUTPUT_DIR/logs"
find "$OUTPUT_DIR/target" -mindepth 1 -maxdepth 1 -exec rm -rf {} +
find "$OUTPUT_DIR/logs" -mindepth 1 -maxdepth 1 -exec rm -rf {} +

docker build -t "$DOCKER_IMAGE" "$PROJECT_DIR"

docker run --rm --shm-size=2g \
  -e "TEST_ENV=$TEST_ENV" \
  -v "$OUTPUT_DIR/target:/app/target" \
  -v "$OUTPUT_DIR/logs:/app/logs" \
  "$DOCKER_IMAGE" \
  mvn -B -ntp test \
  "-Dbrowser=$BROWSER" \
  "-Dtest.environment=$TEST_ENV" \
  -Dheadless=true \
  $SUITE_ARGS

docker run --rm \
  -v "$OUTPUT_DIR/target:/reports" \
  -w /reports \
  node:24-bookworm-slim \
  npx --yes allure@3.33.0 generate allure-results --output allure-report --clean

printf '\nEnvironment: %s\nSurefire results: %s/target/surefire-reports\nAllure report: %s/target/allure-report/index.html\n' \
  "$TEST_ENV" "$OUTPUT_DIR" "$OUTPUT_DIR"
