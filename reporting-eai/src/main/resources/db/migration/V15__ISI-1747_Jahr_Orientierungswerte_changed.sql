--
-- Änderung des Feldes Jahr für SoBoN-Orientierungswerte (Planungs-ursaechlich) und hinzufügen des Feldes Jahr für SoBoN-Orientierungswerte (SoBoN-ursaechlich)
--
BEGIN;

ALTER TABLE isidbuser.abfragevariante
    RENAME COLUMN sobon_orientierungswert_jahr TO sobon_orientierungswert_jahr_planungsursaechlich;

ALTER TABLE isidbuser.abfragevariante
    ADD COLUMN sobon_orientierungswert_jahr_sobon_ursaechlich character varying(255);

END;