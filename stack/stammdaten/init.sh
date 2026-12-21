#!/bin/sh
# Loads the master data from /sql (./sql in the repo) on every start of the stack, as soon as the backend has created the tables.
# Runs in the container stammdaten-init (see ../docker-compose.yml), connection via PGHOST, PGUSER, PGPASSWORD, PGDATABASE.
# The scripts empty the respective table and fill it again, changes made in the UI are lost.
# They run in alphabetical order in one transaction: if one fails, the previous data is kept.
until psql -tAc "select 1 from isidbuser.idealtypische_baurate limit 1" >/dev/null 2>&1; do
    echo "Warte auf die Tabellen des Backends ..."
    sleep 5
done

set --
for datei in /sql/*.sql; do
    set -- "$@" -f "$datei"
done
psql -q -v ON_ERROR_STOP=1 --single-transaction "$@"
echo "Stammdaten eingespielt:" /sql/*.sql
