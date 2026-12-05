#!/usr/bin/env bash
set -euo pipefail

echo "Running flyway dev migration"
mvn -Pdev "flyway:migrate" "$@"
