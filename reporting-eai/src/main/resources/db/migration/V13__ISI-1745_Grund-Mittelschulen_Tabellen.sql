--
-- Erweiterung Datenmodell für den Import von Grundschulen und Mittelschulen
--
BEGIN;

CREATE TABLE isidbuser.grundschulen
(
    schulname character varying(255) NOT NULL,
    schulnummer integer NOT NULL
);

CREATE TABLE isidbuser.mittelschulen
(
    schulname character varying(255) NOT NULL,
    schulnummer integer NOT NULL
);

END;