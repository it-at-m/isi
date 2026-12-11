package de.muenchen.isi.geodataeai.domain.model.type;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class SchulstandortModel implements FeaturePropertiesModel {

    private Long objectId;

    private Long kreisschl;

    private String kreis;

    private Long schulnummer;

    private String schulname;

    private String linkSchule;

    private String verbundname;

    private String verbundnummer;

    private String schulamt;

    private String rabl;

    private String linkRabl;

    private String schulart;

    private Long postleitzahl;

    private String strasse;

    private String internetadresse;

    private Long ebene;

    private BigDecimal winkel;

    private String bedeutungEbene;
}
