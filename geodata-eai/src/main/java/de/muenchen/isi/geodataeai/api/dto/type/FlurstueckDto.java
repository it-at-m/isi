package de.muenchen.isi.geodataeai.api.dto.type;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class FlurstueckDto implements FeaturePropertiesDto {

    private Long objectId;

    private String oid1;

    private Long gemarkung;

    private Long fluerstueckNummerZ;

    private Long fluerstueckNummerN;

    private BigDecimal afl;

    private String lage;

    private BigDecimal gemeinde;

    private Long objektart;

    private Long nutzungsart;

    private Long eigentumsart;

    private BigDecimal flaecheQm;

    private String gemarkungName;

    private BigDecimal flurstueckId;

    private String eigentumsartBedeutung;

    private String gemeindeBedeutung;

    private String nutzungsartBedeutung;
}
