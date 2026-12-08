package de.muenchen.isi.geodataeai.api.dto.type;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class BezirksteilDto implements FeaturePropertiesDto {

    private Long objectId;

    private BigDecimal xCoordinate;

    private BigDecimal yCoordinate;

    private String bezirksteilNummer;

    private BigDecimal flaecheQm;
}
