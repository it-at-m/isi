--
-- Abweichende Verteilung der Plätze einer Einrichtung auf Kitaplanungsbereiche bzw. Grundschulsprengel.
-- Pentaho überträgt die jsonb-Listen [{"planungsbereich": "...", "anteil": 60}, ...] unverändert aus dem Backend.
-- Eine leere Liste bedeutet: alle Plätze gehören zum Planungsbereich der Verortung.
--
BEGIN;

ALTER TABLE isidbuser.infrastruktureinrichtung
    ADD COLUMN IF NOT EXISTS verteilung_kitaplanungsbereiche jsonb,
    ADD COLUMN IF NOT EXISTS verteilung_grundschulsprengel jsonb;

--
-- Anteil der Plätze je Einrichtung, Platzgruppe und Planungsbereich.
--   platzgruppe KITA: Kinderkrippe, Kindergarten und die Krippen-/Kindergartenplätze eines Hauses für Kinder,
--                     verteilt auf Kitaplanungsbereiche (kitaPlbT).
--   platzgruppe HORT: GS-Nachmittagsbetreuung und die Hortplätze eines Hauses für Kinder,
--                     verteilt auf Grundschulsprengel (Schulnummer).
-- Ohne Verteilung liefert die View den ersten Planungsbereich der Verortung mit 100 % (wie die bestehenden Reports).
-- Werte, die keine Liste sind (null), zählen als leere Liste.
-- Die View liefert den Anteil je Planungsbereich.
-- Die konkrete Platzzahl wird von den Reports anhand des Anteils berechnet.
--
CREATE VIEW isidbuser.plaetze_pro_planungsbereich AS
WITH gruppen AS (SELECT id,
                        infrastruktureinrichtung_typ,
                        'KITA'                                                 AS platzgruppe,
                        'KITAPLANUNGSBEREICH'                                  AS planungsbereich_art,
                        CASE WHEN jsonb_typeof(verteilung_kitaplanungsbereiche) = 'array' THEN verteilung_kitaplanungsbereiche ELSE '[]'::jsonb END AS verteilung,
                        verortung -> 'kitaplanungsbereiche' -> 0 ->> 'kitaPlbT' AS planungsbereich_verortung
                 FROM isidbuser.infrastruktureinrichtung
                 WHERE infrastruktureinrichtung_typ IN ('KINDERKRIPPE', 'KINDERGARTEN', 'HAUS_FUER_KINDER')
                 UNION ALL
                 SELECT id,
                        infrastruktureinrichtung_typ,
                        'HORT',
                        'GRUNDSCHULSPRENGEL',
                        CASE WHEN jsonb_typeof(verteilung_grundschulsprengel) = 'array' THEN verteilung_grundschulsprengel ELSE '[]'::jsonb END,
                        verortung -> 'grundschulsprengel' -> 0 ->> 'nummer'
                 FROM isidbuser.infrastruktureinrichtung
                 WHERE infrastruktureinrichtung_typ IN ('HAUS_FUER_KINDER', 'GS_NACHMITTAG_BETREUUNG'))
SELECT g.id                             AS infrastruktureinrichtung_id,
       g.infrastruktureinrichtung_typ,
       g.platzgruppe,
       g.planungsbereich_art,
       e ->> 'planungsbereich'          AS planungsbereich,
       (e ->> 'anteil')::integer        AS anteil,
       true                             AS abweichend_verteilt
FROM gruppen g
         CROSS JOIN LATERAL jsonb_array_elements(g.verteilung) e
UNION ALL
SELECT g.id,
       g.infrastruktureinrichtung_typ,
       g.platzgruppe,
       g.planungsbereich_art,
       g.planungsbereich_verortung,
       100,
       false
FROM gruppen g
WHERE jsonb_array_length(g.verteilung) = 0;

COMMIT;
