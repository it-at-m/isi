package de.muenchen.isi.mastereai.domain.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MuenchenAdresseModel {

    private String adresse;

    private String adressId;

    private Long hausnummer;

    private String buchstabe;

    private String ortsname;

    private String strassenname;

    private PositionModel position;

    private MuenchenAdresseGeoZuordnungModel geozuordnungen;
}
