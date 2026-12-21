-- In diesem SQL-Skript werden zuerst alle bestehenden Datensaetze in der Tabelle
-- versorgungsquote_gruppenstaerke geloescht. Anschließend werden die neuen Datensaetze via
-- insert in die leere Tabelle eingefuegt.

-- PostgreSQL: Der Komplette Skript kann ohne Aenderungen via Copy & Paste in einem
-- Querytool ausgfuehrt werden.
-- Hibernate: die Funktion "gen_random_uuid()" muss zu "uuid()" umgeschrieben werden.


-- Loeschen der Datensaetze aus der Tabelle versorgungsquote_gruppenstaerke
delete
from isidbuser.versorgungsquote_gruppenstaerke;


-- Befuellen der Tabelle Tabelle idealtypische_baurate
insert
into isidbuser.versorgungsquote_gruppenstaerke(id,
                                     created_date_time,
                                     last_modified_date_time,
                                     version,
                                     gueltig_ab,
                                     infrastruktureinrichtung_typ,
                                     gruppenstaerke,
                                     versorgungsquote_planungsursaechlich,
                                     versorgungsquote_sobon_ursaechlich)

values ( gen_random_uuid()
       , now()
       , now()
       , 0
       , '2020-01-01'
       , 'KINDERKRIPPE'
       , 15
       , 0.3
       , 0.4),

       ( gen_random_uuid()
       , now()
       , now()
       , 0
       , '2020-01-01'
       , 'KINDERGARTEN'
       , 30
       , 0.9
       , 0.8),

       ( gen_random_uuid()
       , now()
       , now()
       , 0
       , '2020-01-01'
       , 'GS_NACHMITTAG_BETREUUNG'
       , 40
       , 0.5
       , 0.6),

       ( gen_random_uuid()
       , now()
       , now()
       , 0
       , '2020-01-01'
       , 'GRUNDSCHULE'
       , 60
       , 0.7
       , 0.7),

       ( gen_random_uuid()
       , now()
       , now()
       , 0
       , '2020-01-01'
       , 'HAUS_FUER_KINDER'
       , 25
       , 0.6
       , 0.6),

       ( gen_random_uuid()
       , now()
       , now()
       , 0
       , '2020-01-01'
       , 'MITTELSCHULE'
       , 25
       , 0.8
       , 0.8)
;