package de.muenchen.isi.geodataeai.api.dto;

import de.muenchen.isi.geodataeai.api.dto.geometry.GeometryDto;
import de.muenchen.isi.geodataeai.api.dto.type.FeaturePropertiesDto;
import lombok.Data;

/**
 * @param <TYPE_WITH_ATTRIBUTES> repräsentiert die Klassen welche die Attribute des jeweiligen
 *            Feature-Response beinhalten.
 */
@Data
public class FeatureDto<TYPE_WITH_ATTRIBUTES extends FeaturePropertiesDto> {

    private String type;

    private GeometryDto geometry;

    private TYPE_WITH_ATTRIBUTES properties;
}
