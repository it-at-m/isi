#!/bin/sh
# Spielt die Stammdaten aus /sql (./sql im Repo) einmalig ein, sobald das Backend die Tabellen angelegt hat.
# Läuft im Container stammdaten-init (siehe ../docker-compose.yml), Verbindung über PGHOST, PGUSER, PGPASSWORD, PGDATABASE.
# Die Skripte löschen die jeweilige Tabelle und befüllen sie neu. Sie laufen in einer Transaktion, alphabetisch sortiert.
# Neu einspielen (überschreibt Änderungen aus der Oberfläche): STAMMDATEN_FORCE=true podman compose --profile app up stammdaten-init
until psql -tAc "select 1 from isidbuser.idealtypische_baurate limit 1" >/dev/null 2>&1; do
    echo "Warte auf die Tabellen des Backends ..."
    sleep 5
done

anzahl="$(psql -tAc 'select count(*) from isidbuser.idealtypische_baurate')"
if [ "$anzahl" != "0" ] && [ "${STAMMDATEN_FORCE:-false}" != "true" ]; then
    echo "Stammdaten vorhanden ($anzahl idealtypische Bauraten), nichts zu tun"
    exit 0
fi

set --
for datei in /sql/*.sql; do
    set -- "$@" -f "$datei"
done
psql -v ON_ERROR_STOP=1 --single-transaction "$@"
echo "Stammdaten eingespielt: $(ls /sql)"
