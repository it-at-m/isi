package de.muenchen.isi.geodataeai.infrastructure.entity.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
public enum SpatialRelation {
    INTERSECTS("esriSpatialRelIntersects");

    @Getter
    private final String spatialRel;
}
