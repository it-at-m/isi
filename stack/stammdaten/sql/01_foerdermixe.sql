-- In diesem SQL-Skript werden zuerst alle bestehenden Datensaetze in den Tabellen
-- foerdermix_stamm_foerderarten und foerdermix_stamm geloescht. Anschließend werden
-- die neuen Datensaetze via insert in die leeren Tabellen eingefuegt.

-- Beim Loeschen wird die richtige Reihenfolge beachtet, sodass keine Childelemente in
-- der Tabelle foerdermix_stamm_foerderarten uebrig bleiben. Genauso wird erst die Tabelle
-- foerdermix_stamm mit den Parentelementen befuellt und im anschluss die Tabelle
-- foerdermix_stamm_foerderarten mit den Childelementen

-- PostgreSQL: Der Komplette Skript kann ohne Aenderungen via Copy & Paste in einem 
-- Querytool ausgfuehrt werden.
-- Hibernate: die Funktion "gen_random_uuid()" muss zu "uuid()"" umgeschrieben werden.


-- Löschen der Datensaetze aus den Tabellen
delete
from isidbuser.foerdermix_stamm_foerderarten;
delete
from isidbuser.foerdermix_stamm;


-- Befuellen der Tabelle foerdermix_stamm
insert into isidbuser.foerdermix_stamm(id,
                                       created_date_time,
                                       last_modified_date_time,
                                       version,
                                       bezeichnung,
                                       bezeichnung_jahr)
values (gen_random_uuid(),
        now(),
        now(),
        0,
        'Grundmodell',
        'Basis'),
       (gen_random_uuid(),
        now(),
        now(),
        0,
        'Städtische Fläche',
        'Basis'),
       (gen_random_uuid(),
        now(),
        now(),
        0,
        'Freie Eingabe',
        'Weitere')
;


-- Befuellen der Tabelle foerdermix_stamm_foerderarten
insert into isidbuser.foerdermix_stamm_foerderarten(foerdermix_stamm_id,
                                                    anteil_prozent,
                                                    bezeichnung)

values ((select id from isidbuser.foerdermix_stamm where bezeichnung = 'Grundmodell'), 0,
        'Anteil an freifinanziertem Geschosswohnungsbau')
     , ((select id from isidbuser.foerdermix_stamm where bezeichnung = 'Grundmodell'), 40,
        'Anteil an gefördertem Mietwohnungsbau (EOF)')
     , ((select id from isidbuser.foerdermix_stamm where bezeichnung = 'Grundmodell'), 10,
        'Anteil an Wohneinheiten im MünchenModell')
     , ((select id from isidbuser.foerdermix_stamm where bezeichnung = 'Grundmodell'), 50,
        'Anteil an preisgedämpftem Mietwohnungsbau')


     , ((select id from isidbuser.foerdermix_stamm where bezeichnung = 'Städtische Fläche'), 40,
        'Anteil an freifinanziertem Geschosswohnungsbau')
     , ((select id from isidbuser.foerdermix_stamm where bezeichnung = 'Städtische Fläche'), 10,
        'Anteil an gefördertem Mietwohnungsbau (EOF)')
     , ((select id from isidbuser.foerdermix_stamm where bezeichnung = 'Städtische Fläche'), 30,
        'Anteil an Wohneinheiten im MünchenModell')
     , ((select id from isidbuser.foerdermix_stamm where bezeichnung = 'Städtische Fläche'), 20,
        'Anteil an preisgedämpftem Mietwohnungsbau'),

     , ((select id from isidbuser.foerdermix_stamm where bezeichnung = 'Freie Eingabe'), 0,
        'Anteil an freifinanziertem Geschosswohnungsbau')
     , ((select id from isidbuser.foerdermix_stamm where bezeichnung = 'Freie Eingabe'), 0,
        'Anteil an gefördertem Mietwohnungsbau (EOF)')
     , ((select id from isidbuser.foerdermix_stamm where bezeichnung = 'Freie Eingabe'), 0,
        'Anteil an Wohneinheiten im MünchenModell')
     , ((select id from isidbuser.foerdermix_stamm where bezeichnung = 'Freie Eingabe'), 0,
        'Anteil an preisgedämpftem Mietwohnungsbau')
     , ((select id from isidbuser.foerdermix_stamm where bezeichnung = 'Freie Eingabe'), 0,
        'Anteil an Baugemeinschaften')
     , ((select id from isidbuser.foerdermix_stamm where bezeichnung = 'Freie Eingabe'), 0,
        'Anteil an konzeptionellem Mietwohnungsbau')
     , ((select id from isidbuser.foerdermix_stamm where bezeichnung = 'Freie Eingabe'), 0,
        'Anteil an Ein- und Zweifamilienhäusern')
; 