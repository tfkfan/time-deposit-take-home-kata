#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

compose() {
  docker compose --env-file docker/.env -f docker/docker-compose.yml "$@"
}

case "${1:-up}" in
  up)
    if ! docker image inspect app-service:latest >/dev/null 2>&1; then
      echo "Warning: image 'app-service:latest' not found locally. Build it first:" >&2
      echo "  ./build-image.sh" >&2
    fi
    compose up -d --wait
    ;;
  down)
    shift
    compose down "$@"
    ;;
  logs)
    shift
    compose logs -f --tail=200 "$@"
    ;;
  ps)
    shift
    compose ps "$@"
    ;;
  restart)
    shift
    compose restart "$@"
    ;;
  *)
    echo "Unknown command: ${1:-}" >&2
    echo "Usage: $0 [up|down|logs|ps|restart]" >&2
    exit 1
    ;;
esac
