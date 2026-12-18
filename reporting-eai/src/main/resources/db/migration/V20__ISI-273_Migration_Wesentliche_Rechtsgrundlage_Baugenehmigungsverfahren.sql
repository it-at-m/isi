---
--- Baugenehmigungsverfahren migrieren: Wesentliche Rechtsgrundlage
---
BEGIN;

UPDATE isidbuser.abfragevariante
SET wesentliche_rechtsgrundlage = (
    SELECT jsonb_agg(
                   CASE
                       WHEN elem = '"QUALIFIZIERTER_BEBAUUNGSPLAN"' THEN '"BEPLANTER_BEREICH_PARAGRAPH_30"'::jsonb
                       WHEN elem = '"VORHABENSBEZOGENER_BEBAUUNGSPLAN"' THEN '"BEPLANTER_BEREICH_PARAGRAPH_30"'::jsonb
                       WHEN elem = '"EINFACHER_BEBAUUNGSPLAN_PARAGRAPH_30_IVM_34_35"' THEN '"BEPLANTER_BEREICH_PARAGRAPH_30"'::jsonb
                       WHEN elem = '"SEKTORALER_BEBAUUNGSPLAN_PARAGRAPH_30_IVM_34_35"' THEN '"BEBAUUNGSPLAN_ZUR_WOHNRAUMVERSORGUNG_PARAGRAPH_9_IVM_34"'::jsonb
                       WHEN elem = '"INNENBEREICH"' THEN '"INNENBEREICH"'::jsonb
                       WHEN elem = '"AUSSENBEREICH"' THEN '"AUSSENBEREICH"'::jsonb
                       WHEN elem = '"BEFREIUNG"' THEN '"BEPLANTER_BEREICH_PARAGRAPH_30_MIT_BEFREIUNG_PARAGRAPH_31"'::jsonb
                       WHEN elem = '"FREIE_EINGABE"' THEN '"FREIE_EINGABE"'::jsonb
                       ELSE elem
                       END
           )
    FROM jsonb_array_elements(wesentliche_rechtsgrundlage) AS elem
)
WHERE art_abfragevariante = 'BAUGENEHMIGUNGSVERFAHREN';

ALTER TABLE IF EXISTS isidbuser.abfragevariante
    ADD COLUMN wesentliche_rechtsgrundlage_angaben_zur_befreiung character varying(1000);

END;