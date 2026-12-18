--
-- Tabelle wohneinheiten_pro_foerderart_pro_jahr_transponiert
--
BEGIN;

CREATE TABLE isidbuser.wohneinheiten_pro_foerderart_pro_jahr_transponiert
(

    abfragevariante_fk character varying(36),
    jahr character varying(255),
    we_ein_und_zweifamilienhaeuser numeric(30,15),
    we_freifinanzierter_geschosswobau numeric(30,15),
    we_gefoerderter_mietwobau numeric(30,15),
    we_muenchen_modell numeric(30,15),
    anteil_freifinanzierter_geschosswobau_am_geschosswobau numeric(30,15),
    anteil_gefoerderter_mietwobau_am_geschosswobau numeric(30,15),
    anteil_muenchen_modell_am_geschosswobau numeric(30,15)
);

END;