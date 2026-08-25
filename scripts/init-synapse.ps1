# Generates the Synapse signing key and installs the POC configuration.
# Run once before the first "docker compose up".
$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
$compose = Join-Path $root "docker-compose.yml"

New-Item -ItemType Directory -Force -Path (Join-Path $root "synapse-data") | Out-Null

Write-Host "Generating the Synapse configuration and signing key..."
docker compose -f $compose run --rm synapse generate
if ($LASTEXITCODE -ne 0) { throw "Synapse configuration generation failed" }

Write-Host "Installing the POC homeserver.yaml..."
Copy-Item -Force (Join-Path $root "synapse\homeserver.yaml") (Join-Path $root "synapse-data\homeserver.yaml")

Write-Host "Done. Start the stack with: docker compose up --build -d"
