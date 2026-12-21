--
-- Das initiale SQL-Skript zur Erstellung des Datenbankschemas.
--

-- Dumped from database version 16.1
-- Dumped by pg_dump version 16.1

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: abfrage; Type: TABLE; Schema: isidbuser; Owner: isidbuser
--

CREATE TABLE isidbuser.abfrage (
                                   id character varying(36) NOT NULL,
                                   created_date_time timestamp without time zone,
                                   last_modified_date_time timestamp without time zone,
                                   abfrage_id character varying(36),
                                   art_abfrage character varying(255),
                                   name character varying(255)
);


ALTER TABLE isidbuser.abfrage OWNER TO isidbuser;

--
-- Name: abfragevariante; Type: TABLE; Schema: isidbuser; Owner: isidbuser
--

CREATE TABLE isidbuser.abfragevariante (
                                           id character varying(36) NOT NULL,
                                           created_date_time timestamp without time zone,
                                           last_modified_date_time timestamp without time zone,
                                           abfragevariante_id character varying(36),
                                           abfragevarianten_nr integer,
                                           art_abfragevariante character varying(255),
                                           name character varying(255),
                                           abfrage_fk character varying(36)
);


ALTER TABLE isidbuser.abfragevariante OWNER TO isidbuser;

--
-- Name: abfragevariante_alle_einwohner; Type: TABLE; Schema: isidbuser; Owner: isidbuser
--

CREATE TABLE isidbuser.abfragevariante_alle_einwohner (
                                                          abfragevariante_id character varying(36) NOT NULL,
                                                          anzahl_personen_gesamt numeric(30,15),
                                                          jahr character varying(255)
);


ALTER TABLE isidbuser.abfragevariante_alle_einwohner OWNER TO isidbuser;

--
-- Name: abfragevariante_bedarf_kindergarten; Type: TABLE; Schema: isidbuser; Owner: isidbuser
--

CREATE TABLE isidbuser.abfragevariante_bedarf_kindergarten (
                                                               abfragevariante_id character varying(36) NOT NULL,
                                                               anzahl_gruppen numeric(30,15),
                                                               anzahl_personen_zu_versorgen numeric(30,15),
                                                               anzahl_personen_gesamt numeric(30,15),
                                                               jahr character varying(255)
);


ALTER TABLE isidbuser.abfragevariante_bedarf_kindergarten OWNER TO isidbuser;

--
-- Name: abfragevariante_bedarf_kinderkrippe; Type: TABLE; Schema: isidbuser; Owner: isidbuser
--

CREATE TABLE isidbuser.abfragevariante_bedarf_kinderkrippe (
                                                               abfragevariante_id character varying(36) NOT NULL,
                                                               anzahl_gruppen numeric(30,15),
                                                               anzahl_personen_zu_versorgen numeric(30,15),
                                                               anzahl_personen_gesamt numeric(30,15),
                                                               jahr character varying(255)
);


ALTER TABLE isidbuser.abfragevariante_bedarf_kinderkrippe OWNER TO isidbuser;

--
-- Name: abfragevariante_wohneinheiten; Type: TABLE; Schema: isidbuser; Owner: isidbuser
--

CREATE TABLE isidbuser.abfragevariante_wohneinheiten (
                                                         abfragevariante_id character varying(36) NOT NULL,
                                                         foerderart character varying(255),
                                                         jahr character varying(255),
                                                         wohneinheiten numeric(30,15)
);


ALTER TABLE isidbuser.abfragevariante_wohneinheiten OWNER TO isidbuser;

--
-- Name: bedarf_pro_jahr; Type: TABLE; Schema: isidbuser; Owner: isidbuser
--

CREATE TABLE isidbuser.bedarf_pro_jahr (
                                           id character varying(36) NOT NULL,
                                           created_date_time timestamp without time zone,
                                           last_modified_date_time timestamp without time zone,
                                           anzahl_gruppen numeric(30,15),
                                           anzahl_personen_gesamt numeric(30,15),
                                           anzahl_personen_zu_versorgen numeric(30,15),
                                           art_bedarf character varying(255),
                                           jahr character varying(255),
                                           ursaechlichkeit character varying(255),
                                           abfragevariante_fk character varying(36)
);


ALTER TABLE isidbuser.bedarf_pro_jahr OWNER TO isidbuser;

--
-- Name: test_berechnungsergebnisse_in_jsonb; Type: TABLE; Schema: isidbuser; Owner: isidbuser
--

CREATE TABLE isidbuser.test_berechnungsergebnisse_in_jsonb (
                                                               name_abfrage character varying(255),
                                                               name_abfragevariante character varying(255),
                                                               langfristiger_planungsursaechlicher_bedarf jsonb
);


ALTER TABLE isidbuser.test_berechnungsergebnisse_in_jsonb OWNER TO isidbuser;

--
-- Name: wohneinheiten_pro_foerderart_pro_jahr; Type: TABLE; Schema: isidbuser; Owner: isidbuser
--

CREATE TABLE isidbuser.wohneinheiten_pro_foerderart_pro_jahr (
                                                                 id character varying(36) NOT NULL,
                                                                 created_date_time timestamp without time zone,
                                                                 last_modified_date_time timestamp without time zone,
                                                                 foerderart character varying(255),
                                                                 jahr character varying(255),
                                                                 ursaechlichkeit character varying(255),
                                                                 wohneinheiten numeric(30,15),
                                                                 abfragevariante_fk character varying(36)
);


ALTER TABLE isidbuser.wohneinheiten_pro_foerderart_pro_jahr OWNER TO isidbuser;

--
-- Name: abfrage abfrage_pkey; Type: CONSTRAINT; Schema: isidbuser; Owner: isidbuser
--

ALTER TABLE ONLY isidbuser.abfrage
    ADD CONSTRAINT abfrage_pkey PRIMARY KEY (id);


--
-- Name: abfragevariante abfragevariante_pkey; Type: CONSTRAINT; Schema: isidbuser; Owner: isidbuser
--

ALTER TABLE ONLY isidbuser.abfragevariante
    ADD CONSTRAINT abfragevariante_pkey PRIMARY KEY (id);


--
-- Name: bedarf_pro_jahr bedarf_pro_jahr_pkey; Type: CONSTRAINT; Schema: isidbuser; Owner: isidbuser
--

ALTER TABLE ONLY isidbuser.bedarf_pro_jahr
    ADD CONSTRAINT bedarf_pro_jahr_pkey PRIMARY KEY (id);


--
-- Name: abfragevariante constraint_abfrage_fk_abfragevariante_id_art_abfragevariante; Type: CONSTRAINT; Schema: isidbuser; Owner: isidbuser
--

ALTER TABLE ONLY isidbuser.abfragevariante
    ADD CONSTRAINT constraint_abfrage_fk_abfragevariante_id_art_abfragevariante UNIQUE (abfrage_fk, abfragevariante_id, art_abfragevariante);


--
-- Name: abfrage constraint_abfrage_id_art_abfrage; Type: CONSTRAINT; Schema: isidbuser; Owner: isidbuser
--

ALTER TABLE ONLY isidbuser.abfrage
    ADD CONSTRAINT constraint_abfrage_id_art_abfrage UNIQUE (abfrage_id, art_abfrage);


--
-- Name: bedarf_pro_jahr constraint_abfragevariante_fk_ursaechlichkeit_art_bedarf_jahr; Type: CONSTRAINT; Schema: isidbuser; Owner: isidbuser
--

ALTER TABLE ONLY isidbuser.bedarf_pro_jahr
    ADD CONSTRAINT constraint_abfragevariante_fk_ursaechlichkeit_art_bedarf_jahr UNIQUE (abfragevariante_fk, ursaechlichkeit, art_bedarf, jahr);


--
-- Name: wohneinheiten_pro_foerderart_pro_jahr constraint_abfragevariante_fk_ursaechlichkeit_jahr_foerderart; Type: CONSTRAINT; Schema: isidbuser; Owner: isidbuser
--

ALTER TABLE ONLY isidbuser.wohneinheiten_pro_foerderart_pro_jahr
    ADD CONSTRAINT constraint_abfragevariante_fk_ursaechlichkeit_jahr_foerderart UNIQUE (abfragevariante_fk, ursaechlichkeit, jahr, foerderart);


--
-- Name: wohneinheiten_pro_foerderart_pro_jahr wohneinheiten_pro_foerderart_pro_jahr_pkey; Type: CONSTRAINT; Schema: isidbuser; Owner: isidbuser
--

ALTER TABLE ONLY isidbuser.wohneinheiten_pro_foerderart_pro_jahr
    ADD CONSTRAINT wohneinheiten_pro_foerderart_pro_jahr_pkey PRIMARY KEY (id);


--
-- Name: index_abfrage; Type: INDEX; Schema: isidbuser; Owner: isidbuser
--

CREATE INDEX index_abfrage ON isidbuser.abfragevariante USING btree (abfrage_fk);


--
-- Name: index_abfrage_id_art_abfrage; Type: INDEX; Schema: isidbuser; Owner: isidbuser
--

CREATE INDEX index_abfrage_id_art_abfrage ON isidbuser.abfrage USING btree (abfrage_id, art_abfrage);


--
-- Name: index_abfragevariante_id_art_abfragevariante; Type: INDEX; Schema: isidbuser; Owner: isidbuser
--

CREATE INDEX index_abfragevariante_id_art_abfragevariante ON isidbuser.abfragevariante USING btree (abfragevariante_id, art_abfragevariante);


--
-- Name: index_bedarf_abfragevariante_fk; Type: INDEX; Schema: isidbuser; Owner: isidbuser
--

CREATE INDEX index_bedarf_abfragevariante_fk ON isidbuser.bedarf_pro_jahr USING btree (abfragevariante_fk);


--
-- Name: index_wohneinheiten_abfragevariante_fk; Type: INDEX; Schema: isidbuser; Owner: isidbuser
--

CREATE INDEX index_wohneinheiten_abfragevariante_fk ON isidbuser.wohneinheiten_pro_foerderart_pro_jahr USING btree (abfragevariante_fk);


--
-- Name: wohneinheiten_pro_foerderart_pro_jahr fk3vrdhap3qxvnfbjwkgn728uqa; Type: FK CONSTRAINT; Schema: isidbuser; Owner: isidbuser
--

ALTER TABLE ONLY isidbuser.wohneinheiten_pro_foerderart_pro_jahr
    ADD CONSTRAINT fk3vrdhap3qxvnfbjwkgn728uqa FOREIGN KEY (abfragevariante_fk) REFERENCES isidbuser.abfragevariante(id);


--
-- Name: abfragevariante fk80vj9etldbbmsh7i06mlfd9h0; Type: FK CONSTRAINT; Schema: isidbuser; Owner: isidbuser
--

ALTER TABLE ONLY isidbuser.abfragevariante
    ADD CONSTRAINT fk80vj9etldbbmsh7i06mlfd9h0 FOREIGN KEY (abfrage_fk) REFERENCES isidbuser.abfrage(id);


--
-- Name: bedarf_pro_jahr fkdth6gdqqj52rwv15h9iosarvj; Type: FK CONSTRAINT; Schema: isidbuser; Owner: isidbuser
--

ALTER TABLE ONLY isidbuser.bedarf_pro_jahr
    ADD CONSTRAINT fkdth6gdqqj52rwv15h9iosarvj FOREIGN KEY (abfragevariante_fk) REFERENCES isidbuser.abfragevariante(id);


--
-- PostgreSQL database dump complete
--

