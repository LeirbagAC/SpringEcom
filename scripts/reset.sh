#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "${BASH_SOURCE[0]}")/.."

docker compose -f docker-compose.yaml -f compose.experimento.yaml down -v
docker compose -f docker-compose.yaml -f compose.experimento.yaml up -d --wait
