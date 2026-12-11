package de.muenchen.isi.geodataeai.domain.model;

import de.muenchen.isi.geodataeai.domain.model.geometry.GeometryModel;
import de.muenchen.isi.geodataeai.domain.model.type.FeaturePropertiesModel;
import lombok.Data;

/**
 *
 * @param <TYPE_WITH_ATTRIBUTES> repräsentiert die Klassen welche die Attribute des jeweiligen
 *            Feature-Response beinhalten.
 */
@Data
public class FeatureModel<TYPE_WITH_ATTRIBUTES extends FeaturePropertiesModel> {

    private String type = "Feature";

    private GeometryModel geometry;

    private TYPE_WITH_ATTRIBUTES properties;
}
