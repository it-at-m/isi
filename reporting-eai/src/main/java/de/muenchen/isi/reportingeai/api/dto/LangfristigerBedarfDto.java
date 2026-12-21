package de.muenchen.isi.reportingeai.api.dto;

import java.util.List;
import lombok.Data;

@Data
public class LangfristigerBedarfDto {

    private List<WohneinheitenProFoerderartProJahrDto> wohneinheiten;

    private List<InfrastrukturbedarfProJahrDto> bedarfKinderkrippe;

    private List<InfrastrukturbedarfProJahrDto> bedarfKindergarten;

    private List<PersonenProJahrDto> alleEinwohner;
}
