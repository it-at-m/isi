package de.muenchen.isi.geodataeai.infrastructure.entity;

import java.util.List;
import lombok.Data;

/**
 * Antwort des Arcgis-FeatureServers auf eine Abfrage eines einzelnen Layers
 * ({@code /FeatureServer/<Layer-ID>/query}).
 */
@Data
public class LayerResponse<FEATURE extends Feature> {

    private List<FEATURE> features;

    /**
     * Ist gesetzt, wenn der FeatureServer statt der Features einen Fehler meldet.
     */
    private ArcgisError error;

    /**
     * true, wenn der FeatureServer wegen seiner maximalen Anzahl nicht alle Feature geliefert hat.
     */
    private Boolean exceededTransferLimit;
}
