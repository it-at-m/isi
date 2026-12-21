--
-- Einspielen der Versorgungsquoten Werte 
--
delete
from isidbuser.versorgungsquote_sobon_hort;

insert
into isidbuser.versorgungsquote_sobon_hort(id,
                                           created_date_time,
                                           last_modified_date_time,
                                           version,
                                           beschreibung,
                                           versorgungsquote_sobon)

values ( gen_random_uuid()
       , now()
       , now()
       , 0
       , '33 %'
       , 0.330),

       ( gen_random_uuid()
       , now()
       , now()
       , 0
       , '73 %'
       , 0.730)
;