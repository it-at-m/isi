package de.muenchen.isi.geodataeai.domain.model.type;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class BebauungsplanUmgriffModel implements FeaturePropertiesModel {

    private Long objectId;

    private Integer ebene;

    private String nrVa;

    private String nrPlan;

    private String nr;

    private BigDecimal flaecheQm;

    private String art;

    private String artBedeutung;

    private String ebeneBedeutung;
}
