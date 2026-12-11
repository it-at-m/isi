package de.muenchen.isi.geodataeai.domain.model.type;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class SchulSprengelVerbundModel implements FeaturePropertiesModel {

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
