#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

if [ "${1:-}" = "push" ]; then
  shift
  echo "Building and pushing image with Jib (jib:build)..."
  mvn jib:build "$@"
else
  echo "Building local image with Jib (jib:dockerBuild)..."
  mvn jib:dockerBuild "$@"
fi
