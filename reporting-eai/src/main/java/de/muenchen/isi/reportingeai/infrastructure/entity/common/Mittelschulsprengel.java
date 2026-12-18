package de.muenchen.isi.reportingeai.infrastructure.entity.common;

import lombok.Data;

@Data
public class Mittelschulsprengel {

    private Long nummer;

    private MultiPolygonGeometry multiPolygon;
}
