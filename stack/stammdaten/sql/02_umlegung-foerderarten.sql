-- In diesem SQL-Skript werden zuerst alle bestehenden Datensaetze in der Tabelle
-- umlegung geloescht. Anschließend werden die neuen Datensaetze via
-- insert in die leere Tabelle eingefuegt.

-- PostgreSQL: Der Komplette Skript kann ohne Aenderungen via Copy & Paste in einem
-- Querytool ausgfuehrt werden.
-- Hibernate: die Funktion "gen_random_uuid()" muss zu "uuid()" umgeschrieben werden.


-- Loeschen der Datensaetze aus der Tabelle umlegung
delete
from isidbuser.umlegung_foerderarten;

insert into isidbuser.umlegung_foerderarten (id,
                                             created_date_time,
                                             last_modified_date_time,
                                             version,
                                             bezeichnung,
                                             gueltig_ab,
                                             umlegungsschluessel)
values (gen_random_uuid(),
        now(),
        now(),
        0,
        'Anteil an Wohneinheiten im MünchenModell',
        '2026-01-01',
        '{
          "foerderarten": [
            {
              "bezeichnung": "Anteil an Wohneinheiten im MünchenModell",
              "anteilProzent": 20
            },
            {
              "bezeichnung": "Anteil an Ein- und Zweifamilienhäusern",
              "anteilProzent": 20
            },
            {
              "bezeichnung": "Anteil an freifinanziertem Geschosswohnungsbau",
              "anteilProzent": 20
            },
            {
              "bezeichnung": "Anteil an gefördertem Mietwohnungsbau (EOF)",
              "anteilProzent": 40
            }
          ]
        }'::jsonb),
       (gen_random_uuid(),
        now(),
        now(),
        0,
        'Anteil an Ein- und Zweifamilienhäusern',
        '2026-01-01',
        '{
          "foerderarten": [
            {
              "bezeichnung": "Anteil an Wohneinheiten im MünchenModell",
              "anteilProzent": 0
            },
            {
              "bezeichnung": "Anteil an Ein- und Zweifamilienhäusern",
              "anteilProzent": 0
            },
            {
              "bezeichnung": "Anteil an freifinanziertem Geschosswohnungsbau",
              "anteilProzent": 10
            },
            {
              "bezeichnung": "Anteil an gefördertem Mietwohnungsbau (EOF)",
              "anteilProzent": 90
            }
          ]
        }'::jsonb),
       (gen_random_uuid(),
        now(),
        now(),
        0,
        'Anteil an freifinanziertem Geschosswohnungsbau',
        '2026-01-01',
        '{
          "foerderarten": [
            {
              "bezeichnung": "Anteil an Wohneinheiten im MünchenModell",
              "anteilProzent": 70
            },
            {
              "bezeichnung": "Anteil an Ein- und Zweifamilienhäusern",
              "anteilProzent": 20
            },
            {
              "bezeichnung": "Anteil an freifinanziertem Geschosswohnungsbau",
              "anteilProzent": 10
            },
            {
              "bezeichnung": "Anteil an gefördertem Mietwohnungsbau (EOF)",
              "anteilProzent": 0
            }
          ]
        }'::jsonb),
       (gen_random_uuid(),
        now(),
        now(),
        0,
        'Anteil an gefördertem Mietwohnungsbau (EOF)',
        '2026-01-01',
        '{
          "foerderarten": [
            {
              "bezeichnung": "Anteil an Wohneinheiten im MünchenModell",
              "anteilProzent": 70
            },
            {
              "bezeichnung": "Anteil an Ein- und Zweifamilienhäusern",
              "anteilProzent": 10
            },
            {
              "bezeichnung": "Anteil an freifinanziertem Geschosswohnungsbau",
              "anteilProzent": 10
            },
            {
              "bezeichnung": "Anteil an gefördertem Mietwohnungsbau (EOF)",
              "anteilProzent": 10
            }
          ]
        }'::jsonb),
       (gen_random_uuid(),
        now(),
        now(),
        0,
        'Anteil an Baugemeinschaften',
        '2026-01-01',
        '{
          "foerderarten": [
            {
              "bezeichnung": "Anteil an Wohneinheiten im MünchenModell",
              "anteilProzent": 40
            },
            {
              "bezeichnung": "Anteil an Ein- und Zweifamilienhäusern",
              "anteilProzent": 30
            },
            {
              "bezeichnung": "Anteil an freifinanziertem Geschosswohnungsbau",
              "anteilProzent": 0
            },
            {
              "bezeichnung": "Anteil an gefördertem Mietwohnungsbau (EOF)",
              "anteilProzent": 30
            }
          ]
        }'::jsonb),
       (gen_random_uuid(),
        now(),
        now(),
        0,
        'Anteil an konzeptionellem Mietwohnungsbau',
        '2026-01-01',
        '{
          "foerderarten": [
            {
              "bezeichnung": "Anteil an Wohneinheiten im MünchenModell",
              "anteilProzent": 25
            },
            {
              "bezeichnung": "Anteil an Ein- und Zweifamilienhäusern",
              "anteilProzent": 25
            },
            {
              "bezeichnung": "Anteil an freifinanziertem Geschosswohnungsbau",
              "anteilProzent": 25
            },
            {
              "bezeichnung": "Anteil an gefördertem Mietwohnungsbau (EOF)",
              "anteilProzent": 25
            }
          ]
        }'::jsonb),
       (gen_random_uuid(),
        now(),
        now(),
        0,
        'Anteil an preisgedämpftem Mietwohnungsbau',
        '2026-01-01',
        '{
          "foerderarten": [
            {
              "bezeichnung": "Anteil an Wohneinheiten im MünchenModell",
              "anteilProzent": 0
            },
            {
              "bezeichnung": "Anteil an Ein- und Zweifamilienhäusern",
              "anteilProzent": 50
            },
            {
              "bezeichnung": "Anteil an freifinanziertem Geschosswohnungsbau",
              "anteilProzent": 25
            },
            {
              "bezeichnung": "Anteil an gefördertem Mietwohnungsbau (EOF)",
              "anteilProzent": 25
            }
          ]
        }'::jsonb);