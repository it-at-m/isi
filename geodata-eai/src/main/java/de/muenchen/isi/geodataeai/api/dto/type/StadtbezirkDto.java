package de.muenchen.isi.geodataeai.api.dto.type;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class StadtbezirkDto implements FeaturePropertiesDto {

    private Long objectId;

    private BigDecimal xCoordinate;

    private BigDecimal yCoordinate;

    private String stadtbezirkNummer;

    private String name;

    private BigDecimal flaecheQm;
}
