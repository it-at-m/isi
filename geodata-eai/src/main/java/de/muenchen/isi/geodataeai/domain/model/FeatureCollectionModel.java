package de.muenchen.isi.geodataeai.domain.model;

import java.util.List;
import lombok.Data;

@Data
public class FeatureCollectionModel<FEATURE extends FeatureModel> {

    private String type = "FeatureCollection";

    private List<FEATURE> features;
}
