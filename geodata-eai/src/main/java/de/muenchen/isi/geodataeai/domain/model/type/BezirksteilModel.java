package de.muenchen.isi.geodataeai.domain.model.type;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class BezirksteilModel implements FeaturePropertiesModel {

    private Long objectId;

    private BigDecimal xCoordinate;

    private BigDecimal yCoordinate;

    private String bezirksteilNummer;

    private BigDecimal flaecheQm;
}
