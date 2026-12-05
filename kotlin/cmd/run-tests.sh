#!/usr/bin/env bash

MAVEN_OPTS="-Dmaven.repo.local=.m2repo -Dgitbuildhook.gitconfig.skip=true"

usage() {
  echo "Usage: $0 [--external]"
  echo ""
  echo "Run the project test suites."
  echo ""
  echo "By default this runs the self-contained suite: 'mvn test' (unit and"
  echo "Testcontainers integration tests) followed by 'mvn -Pcucumber test'"
  echo "(the inner Cucumber profile). No external services are required."
  echo ""
  echo "Options:"
  echo "  --external  Run the Cucumber scenarios against an externally running"
  echo "              app and datasource. Requires TEST_BASE_URL, TEST_DB_URL,"
  echo "              TEST_DB_USER and TEST_DB_PASSWORD."
  echo "  --help      Show this usage message."
}

validate_external_env() {
  local missing=""
  for var in TEST_BASE_URL TEST_DB_URL TEST_DB_USER TEST_DB_PASSWORD; do
    if [ -z "${!var:-}" ]; then
      missing="$missing $var"
    fi
  done
  if [ -n "$missing" ]; then
    echo "Missing required environment variables:$missing" >&2
    exit 1
  fi
}

case "${1:-}" in
  --help|-h)
    usage
    ;;
  --external)
    validate_external_env
    mvn $MAVEN_OPTS -Pcucumber-external test
    ;;
  "")
    mvn $MAVEN_OPTS test
    mvn $MAVEN_OPTS -Pcucumber test
    ;;
  *)
    echo "Unknown option: $1" >&2
    usage >&2
    exit 1
    ;;
esac
