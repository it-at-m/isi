package de.muenchen.isi.reportingeai.api.dto.common;

import de.muenchen.isi.reportingeai.api.dto.FoerdermixDto;
import lombok.Data;

@Data
public class SobonBerechnungDto {

    private Boolean isASobonBerechnung;

    private FoerdermixDto sobonFoerdermix;

    private String sobonOrientierungswertJahrSobonUrsaechlich;
}
