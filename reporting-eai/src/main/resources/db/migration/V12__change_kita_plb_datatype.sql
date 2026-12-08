--
-- Ändern des Datentyps der Spalte KITA_PLB von integer zu decimal
--
BEGIN;

ALTER TABLE isidbuser.bevoelkerungsdaten_kita_plb
    ALTER COLUMN kita_plb TYPE decimal(10,1);

ALTER TABLE isidbuser.prognosedaten_kita_plb
    ALTER COLUMN kita_plb TYPE decimal(10,1);

END;