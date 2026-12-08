#!/bin/sh
# Spielt backend-stammdaten.sql einmalig ein, sobald das Backend die Tabellen angelegt hat.
# Läuft im Container stammdaten-init (siehe ../docker-compose.yml), Verbindung über PGHOST, PGUSER, PGPASSWORD, PGDATABASE.
until psql -tAc "select 1 from isidbuser.versorgungsquote_gruppenstaerke limit 1" >/dev/null 2>&1; do
    echo "Warte auf die Tabellen des Backends ..."
    sleep 5
done

anzahl="$(psql -tAc 'select count(*) from isidbuser.versorgungsquote_gruppenstaerke')"
if [ "$anzahl" = "0" ]; then
    psql -v ON_ERROR_STOP=1 -f /backend-stammdaten.sql
    echo "Beispiel-Stammdaten eingespielt"
else
    echo "Stammdaten vorhanden ($anzahl Versorgungsquoten), nichts zu tun"
fi
