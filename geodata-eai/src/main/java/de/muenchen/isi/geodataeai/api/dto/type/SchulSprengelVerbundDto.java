package de.muenchen.isi.geodataeai.api.dto.type;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class SchulSprengelVerbundDto implements FeaturePropertiesDto {

    private Long objectId;

    private Long ebene;

    private BigDecimal xCoordinate;

    private BigDecimal yCoordinate;

    private BigDecimal flaecheQm;

    private Long schulnummer;

    private String verbundnummer;

    private String verbundname;

    private String ebeneBedeutung;
}
