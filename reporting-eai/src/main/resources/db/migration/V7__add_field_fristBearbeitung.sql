--
-- Hinzufügen des Feldes FRIST_BEARBEITUNG bei der Abfrage Tabelle
--
BEGIN;

ALTER TABLE isidbuser.abfrage ADD frist_bearbeitung timestamp without time zone;

END;