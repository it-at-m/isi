--
-- Erweiterung Datenmodell für die Bevölkerungsdaten der KitaPlanungsbereiche
--

BEGIN;

CREATE TABLE isidbuser.bevoelkerungsdaten_kita_plb
(
    kita_plb integer NOT NULL,
    berichtsstand date NOT NULL,
    null_bis_2_jaehrige numeric (10,0) NOT NULL,
    drei_bis_5_jaehrige_und_50_prozent_der_6_jaehrigen numeric (10,1) NOT NULL
);

END;