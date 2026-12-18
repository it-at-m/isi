--
-- Tabelle für den Import von AD-Gruppenmitgliedschaften
-- durch den Pentaho-Job loadAdMemberships (isi-pentaho/jobs/admembership).
--

CREATE TABLE isidbuser.ad_group_memberships (
    ad_group        character varying(255),
    member_dn       character varying(255),
    member_uid      character varying(255),
    member_referat  character varying(255),
    app_ou          character varying(255),
    group_dn        character varying(255),
    subgroup_dn     character varying(255),
    subgroup        character varying(255),
    member_email character varying(255),
    member_department character varying(255)
);