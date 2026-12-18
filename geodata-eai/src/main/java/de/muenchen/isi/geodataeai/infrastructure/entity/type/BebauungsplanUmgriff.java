package de.muenchen.isi.geodataeai.infrastructure.entity.type;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class BebauungsplanUmgriff {

    @JsonProperty("OBJECTID")
    private Long objectId;

    @JsonProperty("EBENE")
    private Integer ebene;

    @JsonProperty("NR_VA")
    private String nrVa;

    @JsonProperty("NR_PLAN")
    private String nrPlan;

    @JsonProperty("NR")
    private String nr;

    @JsonProperty("FLAECHE_QM")
    private BigDecimal flaecheQm;

    @JsonProperty("ART")
    private String art;

    @JsonProperty("ART_BEDEUTUNG")
    private String artBedeutung;

    @JsonProperty("EBENE_BEDEUTUNG")
    private String ebeneBedeutung;

    @JsonProperty("X")
    private BigDecimal x;

    @JsonProperty("Y")
    private BigDecimal y;
}
