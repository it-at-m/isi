package de.muenchen.isi.reportingeai.domain.model;

import de.muenchen.isi.reportingeai.infrastructure.entity.enums.ArtAbfrage;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public abstract class AbfragevarianteModel extends BaseEntityModel {

    private ArtAbfrage artAbfragevariante;

    private Integer abfragevariantenNr;

    private String name;

    private LangfristigerBedarfModel langfristigerPlanungsursaechlicherBedarf;

    private LangfristigerSobonBedarfModel langfristigerSobonursaechlicherBedarf;
}
