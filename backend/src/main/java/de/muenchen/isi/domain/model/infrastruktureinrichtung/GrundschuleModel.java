package de.muenchen.isi.domain.model.infrastruktureinrichtung;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class GrundschuleModel extends InfrastruktureinrichtungModel {

    // TBD: Grundschulsprengel

    public SchuleModel schule;
}
