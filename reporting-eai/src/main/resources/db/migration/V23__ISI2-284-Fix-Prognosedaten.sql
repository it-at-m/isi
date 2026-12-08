BEGIN;

ALTER TABLE isidbuser.prognosedaten_kita_plb
    ALTER COLUMN kita_plb TYPE character varying(5),
    ALTER COLUMN null_bis_2_jaehrige TYPE numeric(15,7),
    ALTER COLUMN drei_bis_5_jaehrige_und_50_prozent_der_6_jaehrigen TYPE numeric(15,7);

ALTER TABLE isidbuser.bevoelkerungsdaten_kita_plb
    ALTER COLUMN kita_plb TYPE character varying(5),
    ALTER COLUMN drei_bis_5_jaehrige_und_50_prozent_der_6_jaehrigen TYPE numeric(10,0);

END;