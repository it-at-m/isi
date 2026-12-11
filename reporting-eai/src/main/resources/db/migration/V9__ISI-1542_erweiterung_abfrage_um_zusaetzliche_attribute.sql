--
-- Erweiterung Datenmodell um Aspekte von ISI-Backend
--

BEGIN;

--
-- Entität: Abfrage
--

ALTER TABLE isidbuser.abfrage
    ADD COLUMN status_abfrage character varying(255),
    ADD COLUMN anmerkung character varying(1000),
    ADD COLUMN bauvorhaben_id character varying(36),
    ADD COLUMN sub character varying(255),
    ADD COLUMN link_eakte character varying(8000),
    ADD COLUMN aktenzeichen_pro_lbk character varying(255),
    ADD COLUMN bebauungsplannummer character varying(255),
    ADD COLUMN sobon_relevant character varying(255),
    ADD COLUMN sobon_jahr character varying(255),
    ADD COLUMN stand_verfahren character varying(255),
    ADD COLUMN stand_verfahren_freie_eingabe character varying(1000),
    ADD COLUMN plz character varying(255),
    ADD COLUMN ort character varying(255),
    ADD COLUMN strasse character varying(255),
    ADD COLUMN hausnummer character varying(255),
    ADD COLUMN latitude double precision,
    ADD COLUMN longitude double precision,
    ADD COLUMN zone character varying(3),
    ADD COLUMN east double precision,
    ADD COLUMN north double precision,
    ADD COLUMN angabe_lage_ergaenzende_adressinformation character varying(255),
    ADD COLUMN verortung jsonb,
    ADD COLUMN offizielle_mitzeichnung character varying(255);

CREATE INDEX IF NOT EXISTS abfrage_bauvorhaben_id
    ON isidbuser.abfrage USING btree (bauvorhaben_id);

ALTER TABLE isidbuser.abfragevariante
    ADD COLUMN satzungsbeschluss timestamp without time zone,
    ADD COLUMN wesentliche_rechtsgrundlage jsonb,
    ADD COLUMN wesentliche_rechtsgrundlage_freie_eingabe character varying(1000),
    ADD COLUMN realisierung_von integer,
    ADD COLUMN gf_wohnen_gesamt numeric(10,2),
    ADD COLUMN gf_wohnen_sobon_ursaechlich numeric(10,2),
    ADD COLUMN gf_wohnen_baurechtlich_genehmigt numeric(10,2),
    ADD COLUMN gf_wohnen_baurechtlich_festgesetzt numeric(10,2),
    ADD COLUMN gf_wohnen_bestandswohnbaurecht numeric(10,2),
    ADD COLUMN gf_wohnen_sonderwohnformen boolean,
    ADD COLUMN gf_wohnen_studentisches_wohnen numeric(10,2),
    ADD COLUMN gf_wohnen_seniorinnen_wohnen numeric(10,2),
    ADD COLUMN gf_wohnen_genossenschaftliches_wohnen numeric(10,2),
    ADD COLUMN gf_wohnen_weiteres_nicht_infrastrukturrelevantes_wohnen  numeric(10,2),
    ADD COLUMN we_gesamt integer,
    ADD COLUMN we_baurechtlich_genehmigt integer,
    ADD COLUMN we_baurechtlich_festgesetzt integer,
    ADD COLUMN we_sonderwohnformen boolean,
    ADD COLUMN we_studentisches_wohnen integer,
    ADD COLUMN we_seniorinnen_wohnen integer,
    ADD COLUMN we_genossenschaftliches_wohnen integer,
    ADD COLUMN we_weiteres_nicht_infrastrukturrelevantes_wohnen integer,
    ADD COLUMN sobon_orientierungswert_jahr character varying(255),
    ADD COLUMN is_a_sobon_berechnung boolean,
    ADD COLUMN sobon_foerdermix jsonb,
    ADD COLUMN stammdaten_gueltig_ab timestamp without time zone,
    ADD COLUMN anmerkung character varying(1000),
    ADD COLUMN has_bauratendatei_input boolean,
    ADD COLUMN anmerkung_bauratendatei_input character varying(1000),
    ADD COLUMN bauratendatei_input jsonb,
    ADD COLUMN anmerkung_fachreferate character varying(1000),
    ADD COLUMN bauabschnitte jsonb;

END;