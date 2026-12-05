#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

mvn verify
mvn jib:dockerBuild
docker compose --env-file docker/.env -f docker/docker-compose.yml up -d --wait
