package de.muenchen.isi.geodataeai.infrastructure.entity.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
public enum SchoolType {
    GRUNDSCHULSPRENGEL(14),

    MITTELSCHULSPRENGEL(24),

    MITTELSCHULVERBUND(34),

    GRUNSCHULVERBUND(44);

    /**
     * Das level definiert im FeatureLayer den jeweiligen Schultypen.
     */
    @Getter
    private final int level;
}
