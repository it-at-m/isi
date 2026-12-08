--
-- Erweiterung Datenmodell um Aspekte von ISI-Backend
--

BEGIN;

--
-- Entität: Bauvorhaben
--

CREATE TABLE isidbuser.bauvorhaben
(
    id character varying(36) NOT NULL,
    relevante_abfragevariante_id character varying(36),
    plz character varying(255),
    ort character varying(255),
    strasse character varying(255),
    hausnummer character varying(255),
    latitude double precision,
    longitude double precision,
    zone character (3),
    east double precision,
    north double precision,
    angabe_lage_ergaenzende_adressinformation character varying(255),
    verortung jsonb,
    grundstuecksgroesse numeric (10,2),
    stand_verfahren character varying(255) NOT NULL,
    sobon_relevant character varying(255) NOT NULL,
    sobon_jahr character varying(255),
    name_vorhaben character varying(255) NOT NULL,
    fis_nummer character varying(255),
    bebauungsplannummer character varying(255),
    bauvorhaben_nummer character varying(255),
    wesentliche_rechtsgrundlage_freie_eingabe character varying(1000),
    stand_verfahren_freie_eingabe character varying(1000),
    anmerkung character varying(1000),
    bearbeitende_person_name character varying(255),
    bearbeitende_person_email character varying(255),
    bearbeitende_person_organisationseinheit character varying(255),
    created_date_time timestamp without time zone,
    last_modified_date_time timestamp without time zone
);

--
-- Name: bauvorhaben_id_index; Type: INDEX; Schema: isidbuser; Owner: isidbuser
--

CREATE INDEX bauvorhaben_id_index ON isidbuser.bauvorhaben USING btree (id);

--
-- Name: bauvorhaben_relevante_abfragevariante_id_index; Type: INDEX; Schema: isidbuser; Owner: isidbuser
--

CREATE INDEX bauvorhaben_relevante_abfragevariante_id_index ON isidbuser.bauvorhaben USING btree (relevante_abfragevariante_id);

--
-- Entität: Infrasturktureinrichtung
--

CREATE TABLE isidbuser.infrastruktureinrichtung
(
    id character varying(36) NOT NULL,
    infrastruktureinrichtung_typ character varying(255) NOT NULL,
    lfd_nr integer NOT NULL,
    name_einrichtung character varying(255) NOT NULL,
    bauvorhaben_id character varying(36),
    status character varying(255) NOT NULL,
    kategorie integer,
    fertigstellungsjahr integer,
    flaeche_gesamtgrundstueck numeric (10,2),
    flaeche_teilgrundstueck numeric (10,2),
    plz character varying(255),
    ort character varying(255),
    strasse character varying(255),
    hausnummer character varying(255),
    latitude double precision,
    longitude double precision,
    zone character (3),
    east double precision,
    north double precision,
    angabe_lage_ergaenzende_adressinformation character varying(255),
    verortung jsonb,
    einrichtungstraeger character varying(255),
    einrichtungstraeger_code character varying(255),
    anzahl_kinderkrippe_gruppen integer,
    anzahl_kinderkrippe_plaetze integer,
    wohnungsnahe_kinderkrippe_plaetze integer,
    anzahl_kindergarten_gruppen integer,
    anzahl_kindergarten_plaetze integer,
    wohnungsnahe_kindergarten_plaetze integer,
    anzahl_hort_gruppen integer,
    anzahl_hort_plaetze integer,
    wohnungsnahe_hort_plaetze integer,
    art_gs_nachmittag_betreuung character varying(255),
    anzahl_klassen integer,
    anzahl_plaetze integer,
    bearbeitende_person_name character varying(255),
    bearbeitende_person_email character varying(255),
    bearbeitende_person_organisationseinheit character varying(255),
    created_date_time timestamp without time zone,
    last_modified_date_time timestamp without time zone
);

--
-- Name: infrastruktureinrichtung_infrastruktureinrichtung_typ_id_index; Type: INDEX; Schema: isidbuser; Owner: isidbuser
--

CREATE INDEX infrastruktureinrichtung_infrastruktureinrichtung_typ_id_index ON isidbuser.infrastruktureinrichtung USING btree (id, infrastruktureinrichtung_typ);

--
-- Name: infrastruktureinrichtung_bauvorhaben_id_index; Type: INDEX; Schema: isidbuser; Owner: isidbuser
--

CREATE INDEX infrastruktureinrichtung_bauvorhaben_id_index ON isidbuser.infrastruktureinrichtung USING btree (bauvorhaben_id);

END;