package de.muenchen.isi.geodataeai.api.dto.type;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class ViertelDto implements FeaturePropertiesDto {

    private Long objectId;

    private BigDecimal xCoordinate;

    private BigDecimal yCoordinate;

    private String viertelNummer;

    private BigDecimal flaecheQm;
}
