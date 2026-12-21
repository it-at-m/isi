-- In diesem SQL-Skript werden zuerst alle bestehenden Datensaetze in der Tabelle
-- idealtypische_baurate geloescht. Anschließend werden die neuen Datensaetze via
-- insert in die leere Tabelle eingefuegt.

-- PostgreSQL: Der Komplette Skript kann ohne Aenderungen via Copy & Paste in einem 
-- Querytool ausgfuehrt werden.
-- Hibernate: die Funktion "gen_random_uuid()" muss zu "uuid()" umgeschrieben werden.


-- Loeschen der Datensaetze aus der Tabelle idealtypische_baurate
delete
from isidbuser.idealtypische_baurate;


-- Befuellen der Tabelle Tabelle idealtypische_baurate
insert
into isidbuser.idealtypische_baurate ( id
                                     , created_date_time
                                     , last_modified_date_time
                                     , version
                                     , bis_exklusiv
                                     , jahresraten
                                     , typ
                                     , von)
values ( gen_random_uuid()
       , now()
       , now()
       , 0
       , 200
       , '[{"jahr":1,"rate":0.20},{"jahr":2,"rate":0.40},{"jahr":3,"rate":0.50}]'::jsonb
       , 'ANZAHL_WOHNEINHEITEN_GESAMT'
       , 0),

       ( gen_random_uuid()
       , now()
       , now()
       , 0
       , 400
       , '[{"jahr":1,"rate":0.25},{"jahr":2,"rate":0.55},{"jahr":3,"rate":0.30},{"jahr":4,"rate":0.30}]'::jsonb
       , 'ANZAHL_WOHNEINHEITEN_GESAMT'
       , 200),

       ( gen_random_uuid()
       , now()
       , now()
       , 0
       , 900
       , '[{"jahr":1,"rate":0.25},{"jahr":2,"rate":0.25},{"jahr":3,"rate":0.30},{"jahr":4,"rate":0.30},{"jahr":5,"rate":0.15}]'::jsonb
       , 'ANZAHL_WOHNEINHEITEN_GESAMT'
       , 400),

       ( gen_random_uuid()
       , now()
       , now()
       , 0
       , 1900
       , '[{"jahr":1,"rate":0.50},{"jahr":2,"rate":0.55},{"jahr":3,"rate":0.45},{"jahr":4,"rate":0.35},{"jahr":5,"rate":0.20},{"jahr":6,"rate":0.40},{"jahr":7,"rate":0.35}]'::jsonb
       , 'ANZAHL_WOHNEINHEITEN_GESAMT'
       , 900),

       ( gen_random_uuid()
       , now()
       , now()
       , 0
       , 2900
       , '[{"jahr":1,"rate":0.15},{"jahr":2,"rate":0.25},{"jahr":3,"rate":0.35},{"jahr":4,"rate":0.45},{"jahr":5,"rate":0.55},{"jahr":6,"rate":0.60},{"jahr":7,"rate":0.70},{"jahr":8,"rate":0.65}]'::jsonb
       , 'ANZAHL_WOHNEINHEITEN_GESAMT'
       , 1900),

       ( gen_random_uuid()
       , now()
       , now()
       , 0
       , 99999999999999999.99
       , '[{"jahr":1,"rate":0.40},{"jahr":2,"rate":0.35},{"jahr":3,"rate":0.25},{"jahr":4,"rate":0.55},{"jahr":5,"rate":0.45},{"jahr":6,"rate":0.40},{"jahr":7,"rate":0.35},{"jahr":8,"rate":0.30},{"jahr":9,"rate":0.25}]'::jsonb
       , 'ANZAHL_WOHNEINHEITEN_GESAMT'
       , 2900),

       ( gen_random_uuid()
       , now()
       , now()
       , 0
       , 20000
       , '[{"jahr":1,"rate":0.30},{"jahr":2,"rate":0.40},{"jahr":3,"rate":0.50}]'::jsonb
       , 'GESCHOSSFLAECHE_WOHNEN_GESAMT'
       , 0),

       ( gen_random_uuid()
       , now()
       , now()
       , 0
       , 40000
       , '[{"jahr":1,"rate":0.05},{"jahr":2,"rate":0.10},{"jahr":3,"rate":0.15},{"jahr":4,"rate":0.20}]'::jsonb
       , 'GESCHOSSFLAECHE_WOHNEN_GESAMT'
       , 20000),

       ( gen_random_uuid()
       , now()
       , now()
       , 0
       , 90000
       , '[{"jahr":1,"rate":0.05},{"jahr":2,"rate":0.10},{"jahr":3,"rate":0.15},{"jahr":4,"rate":0.20},{"jahr":5,"rate":0.5}]'::jsonb
       , 'GESCHOSSFLAECHE_WOHNEN_GESAMT'
       , 40000),

       ( gen_random_uuid()
       , now()
       , now()
       , 0
       , 170000
       , '[{"jahr":1,"rate":0.05},{"jahr":2,"rate":0.10},{"jahr":3,"rate":0.20},{"jahr":4,"rate":0.05},{"jahr":5,"rate":0.05},{"jahr":6,"rate":0.05},{"jahr":7,"rate":0.05}]'::jsonb
       , 'GESCHOSSFLAECHE_WOHNEN_GESAMT'
       , 90000),

       ( gen_random_uuid()
       , now()
       , now()
       , 0
       , 250000
       , '[{"jahr":1,"rate":0.05},{"jahr":2,"rate":0.10},{"jahr":3,"rate":0.20},{"jahr":4,"rate":0.05},{"jahr":5,"rate":0.05},{"jahr":6,"rate":0.05},{"jahr":7,"rate":0.05},{"jahr":8,"rate":0.50}]'::jsonb
       , 'GESCHOSSFLAECHE_WOHNEN_GESAMT'
       , 170000),

       ( gen_random_uuid()
       , now()
       , now()
       , 0
       , 99999999999999999.99
       , '[{"jahr":1,"rate":0.50},{"jahr":2,"rate":0.50},{"jahr":3,"rate":0.50},{"jahr":4,"rate":0.50},{"jahr":5,"rate":0.50},{"jahr":6,"rate":0.50},{"jahr":7,"rate":0.50},{"jahr":8,"rate":0.50},{"jahr":9,"rate":0.50}]'::jsonb
       , 'GESCHOSSFLAECHE_WOHNEN_GESAMT'
       , 250000)
;