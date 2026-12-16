#!/usr/bin/env bash
set -euo pipefail

ACTUATOR_URL="${ACTUATOR_URL:-http://localhost:8080/actuator/metrics}"
OUTPUT_FILE="${1:-metricas.csv}"
INTERVAL_SECONDS=5
CURL_AUTH=()
METRICS=(
  hikaricp.connections.active
  hikaricp.connections.pending
  hikaricp.connections.max
  tomcat.threads.busy
  tomcat.threads.config.max
  process.cpu.usage
  jvm.memory.used
)

if [[ -n "${ACTUATOR_TOKEN:-}" ]]; then
  CURL_AUTH=(-H "Authorization: Bearer $ACTUATOR_TOKEN")
fi

if ! command -v curl >/dev/null 2>&1 || ! command -v jq >/dev/null 2>&1; then
  echo "Este script requer curl e jq." >&2
  exit 1
fi

if [[ ! -e "$OUTPUT_FILE" ]]; then
  {
    printf 'timestamp'
    printf ',%s' "${METRICS[@]}"
    printf '\n'
  } >"$OUTPUT_FILE"
fi

read_metric() {
  local metric="$1"
  curl --fail --silent --show-error "${CURL_AUTH[@]}" "$ACTUATOR_URL/$metric" |
    jq --exit-status -r \
      '[.measurements[] | select(.statistic == "VALUE") | .value] |
       if length > 0 then add else error("métrica sem valores") end'
}

while true; do
  timestamp="$(date --iso-8601=seconds)"
  values=()
  for metric in "${METRICS[@]}"; do
    values+=("$(read_metric "$metric")")
  done

  {
    printf '%s' "$timestamp"
    printf ',%s' "${values[@]}"
    printf '\n'
  } >>"$OUTPUT_FILE"

  sleep "$INTERVAL_SECONDS"
done
