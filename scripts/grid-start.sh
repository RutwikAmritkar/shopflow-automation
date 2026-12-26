#!/usr/bin/env bash
set -euo pipefail

TIMEOUT="${1:-60}"
docker compose up -d

for ((i=0; i<TIMEOUT; i+=2)); do
  if curl -sf http://localhost:4444/status | grep -q '"ready":[[:space:]]*true'; then
    echo "Selenium Grid is ready."
    exit 0
  fi
  sleep 2
done

echo "Selenium Grid did not become ready within ${TIMEOUT}s." >&2
exit 1
