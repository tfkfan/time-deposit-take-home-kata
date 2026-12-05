#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

TEST_BASE_URL="http://localhost:8080" TEST_DB_URL="jdbc:postgresql://localhost:5432/appdb" TEST_DB_USER="postgres" TEST_DB_PASSWORD="postgres" bash cmd/run-tests.sh --external
