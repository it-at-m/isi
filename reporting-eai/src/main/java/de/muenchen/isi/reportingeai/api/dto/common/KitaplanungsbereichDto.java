package de.muenchen.isi.reportingeai.api.dto.common;

import lombok.Data;

@Data
public class KitaplanungsbereichDto {

    private Long kitaPlb;

    private String kitaPlbT;

    private MultiPolygonGeometryDto multiPolygon;
}
