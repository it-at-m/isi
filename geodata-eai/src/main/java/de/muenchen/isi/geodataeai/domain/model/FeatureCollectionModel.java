package de.muenchen.isi.geodataeai.domain.model;

import de.muenchen.isi.geodataeai.domain.model.type.FeaturePropertiesModel;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
public class FeatureCollectionModel<FEATURE extends FeatureModel> {

    private String type = "FeatureCollection";

    private List<FEATURE> features;
}
