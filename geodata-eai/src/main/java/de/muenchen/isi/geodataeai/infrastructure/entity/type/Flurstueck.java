package de.muenchen.isi.geodataeai.infrastructure.entity.type;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class Flurstueck {

    @JsonProperty("OBJECTID")
    private Long objectId;

    @JsonProperty("OID_1")
    private String oid1;

    @JsonProperty("GEMARKUNG")
    private Long gemarkung;

    @JsonProperty("FLSTNR_Z")
    private Long fluerstueckNummerZ;

    @JsonProperty("FLSTNR_N")
    private Long fluerstueckNummerN;

    @JsonProperty("AFL")
    private BigDecimal afl;

    @JsonProperty("LAGE")
    private String lage;

    @JsonProperty("GEMEINDE")
    private BigDecimal gemeinde;

    @JsonProperty("OBJEKTART")
    private Long objektart;

    @JsonProperty("NUTZUNGSART")
    private Long nutzungsart;

    @JsonProperty("EIGENTUMSART")
    private Long eigentumsart;

    @JsonProperty("FLAECHE_QM")
    private BigDecimal flaecheQm;

    @JsonProperty("GEMARKUNG_NAME")
    private String gemarkungName;

    @JsonProperty("FLST_ID")
    private BigDecimal flurstueckId;

    @JsonProperty("EIGENTUMSART_BEDEUTUNG")
    private String eigentumsartBedeutung;

    @JsonProperty("GEMEINDE_BEDEUTUNG")
    private String gemeindeBedeutung;

    @JsonProperty("NUTZUNGSART_BEDEUTUNG")
    private String nutzungsartBedeutung;
}
