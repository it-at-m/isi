--
-- Tabelle Infrastruktureinrichtung anpassen
--

BEGIN;

ALTER TABLE IF EXISTS isidbuser.infrastruktureinrichtung

    ADD COLUMN fertigstellungsmonat integer,
    ADD COLUMN muenchner_kitafoerderung boolean,
    ADD COLUMN mini_kita boolean,
    ADD COLUMN integrationseinrichtung boolean,
    ADD COLUMN name_traeger character varying(255),
    ADD COLUMN gesamtplaetze_nach_be integer,
    ADD COLUMN link_ke_plus character varying(8000),

    ADD COLUMN kinderkrippenplaetze_nach_be integer,
    ADD COLUMN ueberregionale_kinderkrippenplaetze integer,
    ADD COLUMN belegung_kinderkrippenplaetze integer,
    ADD COLUMN soll_belegung_kinderkrippenplaetze_ke_plus integer,
    ADD COLUMN soll_belegung_kinderkrippenplaetze integer,
    ADD COLUMN integrationsplaetze_kinderkrippe_ke_plus integer,
    ADD COLUMN integrationsplaetze_kinderkrippe integer,
    ADD COLUMN belegung_integrationsplaetze_kinderkrippe integer,

    ADD COLUMN kindergartenplaetze_nach_be integer,
    ADD COLUMN ueberregionale_kindergartenplaetze integer,
    ADD COLUMN belegung_kindergartenplaetze integer,
    ADD COLUMN soll_belegung_kindergartenplaetze_ke_plus integer,
    ADD COLUMN soll_belegung_kindergartenplaetze integer,
    ADD COLUMN integrationsplaetze_kindergarten_ke_plus integer,
    ADD COLUMN integrationsplaetze_kindergarten integer,
    ADD COLUMN belegung_integrationsplaetze_kindergarten integer;

COMMIT;
