package de.muenchen.isi.geodataeai.infrastructure.entity.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
public enum FeatureServerLayer {
    STADTBEZIRKE(8),

    BEZIRKSTEILE(9),

    VIERTEL(10),

    SCHULSTANDORT(136),

    SCHULSPRENGEL(137),

    KITAPLANUNGSBEREICHE(145),

    GEMARKUNG(175),

    FLURSTUECKE(189),

    BAUBLOECKE(11),

    BEBAUUNGSPLAN_UMGRIFF(14);

    /**
     * Die id des Layer im FeatureServer für das jeweilige Feature.
     */
    @Getter
    private final int id;
}
