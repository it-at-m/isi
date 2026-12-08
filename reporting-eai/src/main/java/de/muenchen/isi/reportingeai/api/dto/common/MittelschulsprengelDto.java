package de.muenchen.isi.reportingeai.api.dto.common;

import lombok.Data;

@Data
public class MittelschulsprengelDto {

    private Long nummer;

    private MultiPolygonGeometryDto multiPolygon;
}
