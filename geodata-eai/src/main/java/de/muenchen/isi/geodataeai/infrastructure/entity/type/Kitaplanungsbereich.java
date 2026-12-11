package de.muenchen.isi.geodataeai.infrastructure.entity.type;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class Kitaplanungsbereich {

    @JsonProperty("OBJECTID")
    private Long objectId;

    @JsonProperty("KITA_PLB")
    private Long kitaPlb;

    @JsonProperty("KITA_PLB_T")
    private String kitaPlbT;
}
