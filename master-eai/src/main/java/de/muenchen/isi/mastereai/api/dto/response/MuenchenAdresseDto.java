package de.muenchen.isi.mastereai.api.dto.response;

import lombok.Data;

@Data
public class MuenchenAdresseDto {

    private String adresse;

    private String adressId;

    private Long hausnummer;

    private String buchstabe;

    private String ortsname;

    private String strassenname;

    private PositionDto position;

    private MuenchenAdresseGeoZuordnungenDto geozuordnungen;
}
