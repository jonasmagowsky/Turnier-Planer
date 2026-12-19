#!/usr/bin/env sh
# Erstellt einen SQL-Dump der Datenbank in ./backups (Container "bierpong-db" muss laufen).
set -eu
cd "$(dirname "$0")/.."
[ -f .env ] && . ./.env
mkdir -p backups
FILE="backups/bierpong-$(date +%Y-%m-%d_%H-%M).sql"
docker exec bierpong-db pg_dump -U "${POSTGRES_USER:-bierpong}" -d "${POSTGRES_DB:-bierpong}" --clean --if-exists > "$FILE"
echo "Backup gespeichert: $FILE"
