---
--- Größe der Anmerkung auf 2000 erhöhen
---

BEGIN;

ALTER TABLE IF EXISTS isidbuser.abfrage
    ALTER COLUMN anmerkung TYPE character varying(2000);

ALTER TABLE IF EXISTS isidbuser.abfragevariante
    ALTER COLUMN anmerkung TYPE character varying(2000),
    ALTER COLUMN anmerkung_bauratendatei_input TYPE character varying(2000),
    ALTER COLUMN anmerkung_fachreferate TYPE character varying(2000);

END;