package de.muenchen.isi.reportingeai.api.dto.common;

import lombok.Data;

@Data
public class GrundschulsprengelDto {

    private Long nummer;

    private MultiPolygonGeometryDto multiPolygon;
}
