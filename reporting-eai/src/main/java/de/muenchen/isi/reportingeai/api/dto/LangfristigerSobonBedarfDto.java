package de.muenchen.isi.reportingeai.api.dto;

import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class LangfristigerSobonBedarfDto extends LangfristigerBedarfDto {

    private List<InfrastrukturbedarfProJahrDto> bedarfGsNachmittagBetreuung;

    private List<InfrastrukturbedarfProJahrDto> bedarfGrundschule;
}
