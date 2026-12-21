--
-- Umbenennung des Feldes offizielleMitzeichnung zu mitzeichnungBeschlussentwurf
--
BEGIN;

ALTER TABLE isidbuser.abfrage
    RENAME COLUMN offizielle_mitzeichnung TO mitzeichnung_beschlussentwurf;

END;