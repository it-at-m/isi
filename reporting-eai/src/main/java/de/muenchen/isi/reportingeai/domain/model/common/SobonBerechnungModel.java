package de.muenchen.isi.reportingeai.domain.model.common;

import de.muenchen.isi.reportingeai.api.dto.FoerdermixDto;
import lombok.Data;

@Data
public class SobonBerechnungModel {

    private Boolean isASobonBerechnung;

    private FoerdermixDto sobonFoerdermix;

    private String sobonOrientierungswertJahrSobonUrsaechlich;
}
