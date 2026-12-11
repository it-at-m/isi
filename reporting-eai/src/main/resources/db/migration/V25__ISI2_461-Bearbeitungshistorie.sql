--
-- Tabelle Abfrage um Bearbeitungshistorie erweitern
--

BEGIN;

ALTER TABLE isidbuser.abfrage
    ADD COLUMN bearbeitungshistorie jsonb;

END;