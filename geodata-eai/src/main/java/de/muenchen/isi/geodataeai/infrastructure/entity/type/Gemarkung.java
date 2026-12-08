package de.muenchen.isi.geodataeai.infrastructure.entity.type;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class Gemarkung {

    @JsonProperty("OBJECTID")
    private Long objectId;

    @JsonProperty("OID_1")
    private String oid1;

    @JsonProperty("GEMARKUNG")
    private BigDecimal gemarkung;

    @JsonProperty("GEMARKUNG_NAME")
    private String gemarkungName;
}
