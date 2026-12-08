package de.muenchen.isi.reportingeai.api.dto.common;

import lombok.Data;

@Data
public class BezirksteilDto {

    private String nummer;

    private MultiPolygonGeometryDto multiPolygon;
}
