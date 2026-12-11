--
-- Erweiterung Datenmodell für die Prognosedaten der KitaPlanungsbereiche
--

BEGIN;

CREATE TABLE isidbuser.prognosedaten_kita_plb
(
    kita_plb integer NOT NULL,
    jahr integer NOT NULL,
    null_bis_2_jaehrige numeric (10,0) NOT NULL,
    drei_bis_5_jaehrige_und_50_prozent_der_6_jaehrigen numeric (10,0) NOT NULL
);

END;