package de.muenchen.isi.geodataeai.infrastructure.entity;

import java.util.List;
import lombok.Data;

@Data
public class LayerResponse<LAYER extends Layer> {

    private List<LAYER> layers;

    /**
     * Ist gesetzt, wenn der FeatureServer statt der Layer einen Fehler meldet.
     */
    private ArcgisError error;
}
