package de.muenchen.isi.geodataeai.infrastructure.entity.type;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class Schulstandort {

    @JsonProperty("OBJECTID")
    private Long objectId;

    @JsonProperty("KREISSCHL")
    private Long kreisschl;

    @JsonProperty("KREIS")
    private String kreis;

    @JsonProperty("SCHULNR")
    private Long schulnummer;

    @JsonProperty("SCHULNAME")
    private String schulname;

    @JsonProperty("SCHULLINK")
    private String linkSchule;

    @JsonProperty("VERBUNDNAM")
    private String verbundname;

    @JsonProperty("VERBUNDNR")
    private String verbundnummer;

    @JsonProperty("SCHULAMT")
    private String schulamt;

    @JsonProperty("RABL")
    private String rabl;

    @JsonProperty("RABLLINK")
    private String linkRabl;

    @JsonProperty("SCHULART")
    private String schulart;

    @JsonProperty("PLZ")
    private Long postleitzahl;

    @JsonProperty("STRASSE")
    private String strasse;

    @JsonProperty("INTERNETADRESSE")
    private String internetadresse;

    @JsonProperty("EBENE")
    private Long ebene;

    @JsonProperty("WINKEL")
    private BigDecimal winkel;

    @JsonProperty("EBENE_BEDEUTUNG")
    private String bedeutungEbene;
}
