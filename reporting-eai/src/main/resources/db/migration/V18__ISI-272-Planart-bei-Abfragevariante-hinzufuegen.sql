---
--- Spalte stand_verfahren ändern in verfahrensstand
---

BEGIN;

ALTER TABLE IF EXISTS isidbuser.abfrage
    RENAME COLUMN stand_verfahren TO verfahrensstand;

ALTER TABLE IF EXISTS isidbuser.abfrage
    RENAME COLUMN stand_verfahren_freie_eingabe TO verfahrensstand_freie_eingabe;

UPDATE isidbuser.abfrage
SET verfahrensstand = CASE
        WHEN verfahrensstand = 'VORBEREITUNG_AUFSTELLUNGSBESCHLUSS' THEN 'SIMULIERT_VORBEREITUNG_AUFSTELLUNGSBESCHLUSS'
        WHEN verfahrensstand = 'VORBEREITUNG_WETTBEWERBAUSLOBUNG' THEN 'SIMULIERT_VORBEREITUNG_WETTBEWERBAUSLOBUNG'
        WHEN verfahrensstand = 'RECHTSVERBINDLICHKEIT_AMTSBLATT' THEN 'INKRAFTGETRETEN_VEROEFFENTLICHUNG_AMTSBLATT'
        WHEN verfahrensstand = 'AUFTEILUNGSPLAN' THEN 'INKRAFTGETRETEN_FOERDERMIXPLAN'
        WHEN verfahrensstand = 'VORLIEGENDER_SATZUNGSBESCHLUSS' THEN 'FREIE_EINGABE'
        WHEN verfahrensstand = 'VORBEREITUNG_ECKDATENBESCHLUSS' THEN 'FREIE_EINGABE'
        ELSE verfahrensstand
    END
WHERE ART_ABFRAGE = 'BAULEITPLANVERFAHREN';

---
--- Bauleitplanverfahren migrieren: Wesentliche Rechtsgrundlage -> Planart
---

ALTER TABLE IF EXISTS isidbuser.abfragevariante
    ADD COLUMN planart jsonb,
    ADD COLUMN planart_freie_eingabe character varying(1000);

UPDATE isidbuser.abfragevariante
SET planart = wesentliche_rechtsgrundlage,
    planart_freie_eingabe = wesentliche_rechtsgrundlage_freie_eingabe,
    wesentliche_rechtsgrundlage = null,
    wesentliche_rechtsgrundlage_freie_eingabe = null
WHERE art_abfragevariante = 'BAULEITPLANVERFAHREN';

UPDATE isidbuser.abfragevariante
SET planart = (
    SELECT jsonb_agg(
                   CASE
                       WHEN elem = '"EINFACHER_BEBAUUNGSPLAN_PARAGRAPH_30"' THEN '"EINFACHER_BEBAUUNGSPLAN"'::jsonb
                       WHEN elem = '"SEKTORALER_BEBAUUNGSPLAN_PARAGRAPH_9"' THEN '"BEBAUUNGSPLAN_ZUR_WOHNRAUMVERSORGUNG"'::jsonb
                       ELSE elem
                       END
           )
    FROM jsonb_array_elements(planart) AS elem
)
WHERE art_abfragevariante = 'BAULEITPLANVERFAHREN';

END;