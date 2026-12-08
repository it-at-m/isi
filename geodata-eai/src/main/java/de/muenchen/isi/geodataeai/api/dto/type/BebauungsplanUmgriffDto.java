package de.muenchen.isi.geodataeai.api.dto.type;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class BebauungsplanUmgriffDto implements FeaturePropertiesDto {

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
