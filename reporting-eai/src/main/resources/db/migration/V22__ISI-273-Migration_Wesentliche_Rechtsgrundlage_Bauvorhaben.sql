---
--- Bauvorhaben migrieren: Wesentliche Rechtsgrundlage
---
BEGIN;

ALTER TABLE IF EXISTS isidbuser.bauvorhaben
    RENAME COLUMN stand_verfahren TO verfahrensstand;

ALTER TABLE IF EXISTS isidbuser.bauvorhaben
    RENAME COLUMN stand_verfahren_freie_eingabe TO verfahrensstand_freie_eingabe;

ALTER TABLE IF EXISTS isidbuser.bauvorhaben
    ADD COLUMN wesentliche_rechtsgrundlage_angaben_zur_befreiung character varying(1000);

END;