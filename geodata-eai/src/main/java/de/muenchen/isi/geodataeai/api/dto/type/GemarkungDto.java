package de.muenchen.isi.geodataeai.api.dto.type;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class GemarkungDto implements FeaturePropertiesDto {

    private Long objectId;

    private String oid1;

    private BigDecimal gemarkung;

    private String gemarkungName;
}
