package de.muenchen.isi.geodataeai.infrastructure.entity.type;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class Viertel {

    @JsonProperty("OBJECTID")
    private Long objectId;

    @JsonProperty("X")
    private BigDecimal xCoordinate;

    @JsonProperty("Y")
    private BigDecimal yCoordinate;

    @JsonProperty("VI_NUMMER")
    private String viertelNummer;

    @JsonProperty("FLAECHE_QM")
    private BigDecimal flaecheQm;
}
