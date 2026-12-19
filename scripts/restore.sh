#!/usr/bin/env sh
# Spielt einen SQL-Dump wieder ein:  ./scripts/restore.sh backups/bierpong-2026-12-19_23-00.sql
# Achtung: überschreibt den aktuellen Datenbankinhalt.
set -eu
cd "$(dirname "$0")/.."
[ -f .env ] && . ./.env
[ $# -eq 1 ] || { echo "Aufruf: $0 <backup.sql>"; exit 1; }
docker exec -i bierpong-db psql -U "${POSTGRES_USER:-bierpong}" -d "${POSTGRES_DB:-bierpong}" -v ON_ERROR_STOP=1 < "$1"
echo "Wiederhergestellt aus $1"
