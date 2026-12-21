--
-- Tabelle Infrastruktureinrichtung erweitern
--

BEGIN;

ALTER TABLE IF EXISTS isidbuser.infrastruktureinrichtung
    ADD COLUMN anlass_planung character varying(255),
    ADD COLUMN kooperation character varying(255),
    ADD COLUMN kooperation_freie_eingabe character varying(1000),
    ADD COLUMN sobon_relevant character varying(255);

END;
