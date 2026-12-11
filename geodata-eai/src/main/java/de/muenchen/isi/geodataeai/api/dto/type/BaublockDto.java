package de.muenchen.isi.geodataeai.api.dto.type;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class BaublockDto implements FeaturePropertiesDto {

    private Long objectId;

    private String blNummer;

    private BigDecimal flaecheQm;
}
