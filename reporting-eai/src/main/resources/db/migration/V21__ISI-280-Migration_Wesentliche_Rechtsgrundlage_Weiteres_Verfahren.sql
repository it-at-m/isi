---
--- Weiteres Verfahren migrieren: Wesentliche Rechtsgrundlage
---
BEGIN;

UPDATE isidbuser.abfragevariante
SET wesentliche_rechtsgrundlage = (
    SELECT jsonb_agg(
                   CASE
                       WHEN elem = '"EINFACHER_BEBAUUNGSPLAN_PARAGRAPH_30_IVM_34_35"' THEN '"EINFACHER_BEBAUUNGSPLAN"'::jsonb
                       WHEN elem = '"EINFACHER_BEBAUUNGSPLAN_PARAGRAPH_30"' THEN '"EINFACHER_BEBAUUNGSPLAN"'::jsonb
                       WHEN elem = '"QUALIFIZIERTER_BEBAUUNGSPLAN"' THEN '"QUALIFIZIERTER_BEBAUUNGSPLAN"'::jsonb
                       WHEN elem = '"VORHABENSBEZOGENER_BEBAUUNGSPLAN"' THEN '"VORHABENSBEZOGENER_BEBAUUNGSPLAN"'::jsonb
                       WHEN elem = '"SEKTORALER_BEBAUUNGSPLAN_PARAGRAPH_30_IVM_34_35"' THEN '"BEBAUUNGSPLAN_ZUR_WOHNRAUMVERSORGUNG"'::jsonb
                       WHEN elem = '"SEKTORALER_BEBAUUNGSPLAN_PARAGRAPH_9"' THEN '"BEBAUUNGSPLAN_ZUR_WOHNRAUMVERSORGUNG"'::jsonb
                       WHEN elem = '"INNENBEREICH"' THEN '"INNENBEREICH"'::jsonb
                       WHEN elem = '"AUSSENBEREICH"' THEN '"AUSSENBEREICH"'::jsonb
                       WHEN elem = '"BEFREIUNG"' THEN '"BEFREIUNG"'::jsonb
                       WHEN elem = '"FREIE_EINGABE"' THEN '"FREIE_EINGABE"'::jsonb
                       ELSE elem
                       END
           )
    FROM jsonb_array_elements(wesentliche_rechtsgrundlage) AS elem
)
WHERE art_abfragevariante = 'WEITERES_VERFAHREN';

END;