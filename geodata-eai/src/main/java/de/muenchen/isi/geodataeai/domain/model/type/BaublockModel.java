package de.muenchen.isi.geodataeai.domain.model.type;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class BaublockModel implements FeaturePropertiesModel {

    private Long objectId;

    private String blNummer;

    private BigDecimal flaecheQm;
}
