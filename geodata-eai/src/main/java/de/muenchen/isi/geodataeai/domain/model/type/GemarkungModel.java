package de.muenchen.isi.geodataeai.domain.model.type;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class GemarkungModel implements FeaturePropertiesModel {

    private Long objectId;

    private String oid1;

    private BigDecimal gemarkung;

    private String gemarkungName;
}
