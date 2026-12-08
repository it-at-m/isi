package de.muenchen.isi.reportingeai.domain.model;

import java.util.List;
import lombok.Data;

@Data
public class LangfristigerBedarfModel {

    private List<WohneinheitenProFoerderartProJahrModel> wohneinheiten;

    private List<InfrastrukturbedarfProJahrModel> bedarfKinderkrippe;

    private List<InfrastrukturbedarfProJahrModel> bedarfKindergarten;

    private List<PersonenProJahrModel> alleEinwohner;
}
