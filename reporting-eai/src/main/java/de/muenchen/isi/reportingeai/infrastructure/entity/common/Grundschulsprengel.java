package de.muenchen.isi.reportingeai.infrastructure.entity.common;

import lombok.Data;

@Data
public class Grundschulsprengel {

    private Long nummer;

    private MultiPolygonGeometry multiPolygon;
}
