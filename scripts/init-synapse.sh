#!/usr/bin/env bash
# Generates the Synapse signing key / log config, then installs the POC homeserver.yaml.
# Run once before the first "docker compose up".
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

mkdir -p "$ROOT/synapse-data"

echo "Generating the Synapse configuration and signing key..."
docker compose -f "$ROOT/docker-compose.yml" run --rm synapse generate

echo "Installing the POC homeserver.yaml..."
cp -f "$ROOT/synapse/homeserver.yaml" "$ROOT/synapse-data/homeserver.yaml"

echo "Done. Start the stack with: docker compose up --build"
