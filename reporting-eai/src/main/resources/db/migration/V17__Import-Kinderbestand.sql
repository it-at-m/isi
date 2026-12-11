-- Vx__change_berichtsstand_to_jahr_and_jahr_to_varchar.sql

----------------------------------------------------------------------
-- 1) Tabelle: bevoelkerungsdaten_kita_plb
--    - aus DATE "berichtsstand" das Jahr extrahieren
--    - neue Spalte "jahr" als VARCHAR(4) anlegen
--    - "berichtsstand" anschließend entfernen
----------------------------------------------------------------------

ALTER TABLE isidbuser.bevoelkerungsdaten_kita_plb
    ADD COLUMN jahr VARCHAR(4) NOT NULL;

UPDATE isidbuser.bevoelkerungsdaten_kita_plb
SET jahr = TO_CHAR(berichtsstand, 'YYYY');

ALTER TABLE isidbuser.bevoelkerungsdaten_kita_plb
    DROP COLUMN berichtsstand;

----------------------------------------------------------------------
-- 2) Tabelle: prognosedaten_kita_plb
--    - Spalte "jahr" von INTEGER auf VARCHAR(4) ändern
--      (Wert wird per CAST in Text umgewandelt)
----------------------------------------------------------------------

ALTER TABLE isidbuser.prognosedaten_kita_plb
    ALTER COLUMN jahr TYPE VARCHAR(4)
    USING jahr::text;
