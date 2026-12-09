#!/bin/sh
# Spielt die Stammdaten aus /sql (./sql im Repo) bei jedem Start des Stacks ein, sobald das Backend die Tabellen angelegt hat.
# Läuft im Container stammdaten-init (siehe ../docker-compose.yml), Verbindung über PGHOST, PGUSER, PGPASSWORD, PGDATABASE.
# Die Skripte leeren die jeweilige Tabelle und befüllen sie neu, Änderungen aus der Oberfläche gehen dabei verloren.
# Sie laufen alphabetisch sortiert in einer Transaktion: Schlägt eines fehl, bleiben die bisherigen Daten erhalten.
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
