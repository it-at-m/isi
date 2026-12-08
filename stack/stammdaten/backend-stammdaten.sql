-- Beispiel-Stammdaten für die Bedarfsberechnung (Versorgungsquoten, Gruppenstärken), die nicht über Flyway
-- oder die CSV-Importe angelegt werden. Plausible Beispielwerte, keine fachlich gültigen Planungsgrundlagen.
SET search_path = isidbuser;

INSERT INTO versorgungsquote_gruppenstaerke
    (id, created_date_time, last_modified_date_time, version, gruppenstaerke, gueltig_ab, infrastruktureinrichtung_typ,
     versorgungsquote_planungsursaechlich, versorgungsquote_sobon_ursaechlich)
VALUES
    (gen_random_uuid()::text, now(), now(), 0, 12, '2014-01-01', 'KINDERKRIPPE', 0.600, 0.600),
    (gen_random_uuid()::text, now(), now(), 0, 25, '2014-01-01', 'KINDERGARTEN', 0.900, 0.900),
    (gen_random_uuid()::text, now(), now(), 0, 22, '2014-01-01', 'HAUS_FUER_KINDER', 0.750, 0.750),
    (gen_random_uuid()::text, now(), now(), 0, 25, '2014-01-01', 'GS_NACHMITTAG_BETREUUNG', 0.800, 0.800),
    (gen_random_uuid()::text, now(), now(), 0, 28, '2014-01-01', 'GRUNDSCHULE', 1.000, 1.000),
    (gen_random_uuid()::text, now(), now(), 0, 25, '2014-01-01', 'MITTELSCHULE', 1.000, 1.000)
ON CONFLICT DO NOTHING;

INSERT INTO versorgungsquote_sobon_hort
    (id, created_date_time, last_modified_date_time, version, beschreibung, versorgungsquote_sobon)
VALUES
    (gen_random_uuid()::text, now(), now(), 0, 'Beispielwert', 0.800)
ON CONFLICT DO NOTHING;
