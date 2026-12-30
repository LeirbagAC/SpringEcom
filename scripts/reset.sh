#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "${BASH_SOURCE[0]}")/.."

if ! docker image inspect springecom:experimento >/dev/null 2>&1; then
  echo "Imagem springecom:experimento não encontrada. Execute ./scripts/build.sh antes do reset." >&2
  exit 1
fi

docker compose -f docker-compose.yaml -f compose.experimento.yaml down -v
docker compose -f docker-compose.yaml -f compose.experimento.yaml up -d --build --wait
