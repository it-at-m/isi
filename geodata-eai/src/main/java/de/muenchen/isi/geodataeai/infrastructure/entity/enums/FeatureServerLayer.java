package de.muenchen.isi.geodataeai.infrastructure.entity.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
public enum FeatureServerLayer {
    STADTBEZIRKE("Administrative_Gliederung", 15),

    BEZIRKSTEILE("Administrative_Gliederung", 16),

    VIERTEL("Administrative_Gliederung", 17),

    BAUBLOECKE("Administrative_Gliederung", 18),

    SCHULSTANDORT("Schulsprengel", 5),

    GRUNDSCHULSPRENGEL("Schulsprengel", 4),

    MITTELSCHULSPRENGEL("Schulsprengel", 1),

    KITAPLANUNGSBEREICHE("Kitaplanungsbereiche", 11),

    GEMARKUNG("Gemarkungen", 96),

    FLURSTUECKE("Stadtgrundkarte", 28),

    BEBAUUNGSPLAN_UMGRIFF("Bebauungspläne", 3);

    /**
     * Der Name des Arcgis-FeatureServer-Dienstes in dem sich der Layer befindet.
     */
    @Getter
    private final String service;

    /**
     * Die id des Layer im FeatureServer-Dienst für das jeweilige Feature.
     */
    @Getter
    private final int id;
}
