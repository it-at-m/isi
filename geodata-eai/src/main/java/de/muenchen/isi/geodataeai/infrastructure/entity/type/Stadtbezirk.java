package de.muenchen.isi.geodataeai.infrastructure.entity.type;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class Stadtbezirk {

    @JsonProperty("OBJECTID")
    private Long objectId;

    @JsonProperty("X")
    private BigDecimal xCoordinate;

    @JsonProperty("Y")
    private BigDecimal yCoordinate;

    @JsonProperty("SB_NUMMER")
    private String stadtbezirkNummer;

    @JsonProperty("NAME")
    private String name;

    @JsonProperty("FLAECHE_QM")
    private BigDecimal flaecheQm;
}
