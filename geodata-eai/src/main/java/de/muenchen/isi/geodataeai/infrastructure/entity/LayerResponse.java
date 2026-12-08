package de.muenchen.isi.geodataeai.infrastructure.entity;

import java.util.List;
import lombok.Data;

@Data
public class LayerResponse<LAYER extends Layer> {

    private List<LAYER> layers;
}
