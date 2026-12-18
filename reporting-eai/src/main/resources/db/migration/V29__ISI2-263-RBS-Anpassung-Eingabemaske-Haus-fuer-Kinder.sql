BEGIN;

--
-- Anpassungen der Infrastruktureinrichtung
--
ALTER TABLE IF EXISTS isidbuser.infrastruktureinrichtung
    RENAME COLUMN wohnungsnahe_hort_plaetze TO wohnungsnahe_hortplaetze;

ALTER TABLE IF EXISTS isidbuser.infrastruktureinrichtung
    DROP COLUMN IF EXISTS anzahl_hort_gruppen,
    DROP COLUMN IF EXISTS anzahl_hort_plaetze,

    ADD COLUMN IF NOT EXISTS kitz boolean,
    ADD COLUMN IF NOT EXISTS hortplaetze_nach_be integer,
    ADD COLUMN IF NOT EXISTS belegung_hortplaetze integer,
    ADD COLUMN IF NOT EXISTS ueberregionale_hortplaetze integer,
    ADD COLUMN IF NOT EXISTS soll_belegung_hortplaetze_ke_plus integer,
    ADD COLUMN IF NOT EXISTS soll_belegung_hortplaetze integer,
    ADD COLUMN IF NOT EXISTS integrationsplaetze_hort_ke_plus integer,
    ADD COLUMN IF NOT EXISTS integrationsplaetze_hort integer,
    ADD COLUMN IF NOT EXISTS belegung_integrationsplaetze_hort integer;

COMMIT;

