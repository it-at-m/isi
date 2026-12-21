package de.muenchen.isi.geodataeai.infrastructure.entity;

import de.muenchen.isi.geodataeai.infrastructure.entity.geometry.ArcgisGeometry;
import lombok.Data;

/**
 * @param <TYPE_WITH_ATTRIBUTES> repräsentiert die Klassen welche die Attribute des jeweiligen
 *            Feature-Response beinhalten.
 */
@Data
public class Feature<TYPE_WITH_ATTRIBUTES> {

    private ArcgisGeometry geometry;

    private TYPE_WITH_ATTRIBUTES attributes;
}
