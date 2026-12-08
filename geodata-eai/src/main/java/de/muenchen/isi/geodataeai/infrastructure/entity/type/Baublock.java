package de.muenchen.isi.geodataeai.infrastructure.entity.type;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class Baublock {

    @JsonProperty("OBJECTID")
    private Long objectId;

    @JsonProperty("BL_NUMMER")
    private String blNummer;

    @JsonProperty("FLAECHE_QM")
    private BigDecimal flaecheQm;

    @JsonProperty("X")
    private BigDecimal x;

    @JsonProperty("Y")
    private BigDecimal y;
}
