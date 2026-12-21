--
-- Entfernen nicht erforderlicher Tabellen, Indizes, Constraints, ... welche nicht benötigt werden
-- und durch die initiale Entwicklung in der Datenbank erstellt wurden.
--

DROP TABLE IF EXISTS isidbuser.abfragevariante_alle_einwohner CASCADE;

DROP TABLE IF EXISTS isidbuser.abfragevariante_bedarf_kindergarten CASCADE;

DROP TABLE IF EXISTS isidbuser.abfragevariante_bedarf_kinderkrippe CASCADE;

DROP TABLE IF EXISTS isidbuser.abfragevariante_wohneinheiten CASCADE;

DROP TABLE IF EXISTS isidbuser.test_berechnungsergebnisse_in_jsonb CASCADE;
