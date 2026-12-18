package de.muenchen.isi.geodataeai.infrastructure.entity.type;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class SchulSprengelVerbund {

    @JsonProperty("OBJECTID")
    private Long objectId;

    @JsonProperty("EBENE")
    private Long ebene;

    @JsonProperty("X")
    private BigDecimal xCoordinate;

    @JsonProperty("Y")
    private BigDecimal yCoordinate;

    @JsonProperty("FLAECHE_QM")
    private BigDecimal flaecheQm;

    @JsonProperty("SCHULNR")
    private Long schulnummer;

    @JsonProperty("VERBUNDNR")
    private String verbundnummer;

    @JsonProperty("VERBUNDNAM")
    private String verbundname;

    @JsonProperty("EBENE_BEDEUTUNG")
    private String ebeneBedeutung;
}
