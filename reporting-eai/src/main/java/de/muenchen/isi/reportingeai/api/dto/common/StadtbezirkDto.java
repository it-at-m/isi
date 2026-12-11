package de.muenchen.isi.reportingeai.api.dto.common;

import lombok.Data;

@Data
public class StadtbezirkDto {

    private String nummer;

    private String name;

    private MultiPolygonGeometryDto multiPolygon;
}
