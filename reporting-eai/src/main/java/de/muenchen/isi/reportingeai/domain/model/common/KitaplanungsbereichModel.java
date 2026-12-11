package de.muenchen.isi.reportingeai.domain.model.common;

import lombok.Data;

@Data
public class KitaplanungsbereichModel {

    private Long kitaPlb;

    private String kitaPlbT;

    private MultiPolygonGeometryModel multiPolygon;
}
