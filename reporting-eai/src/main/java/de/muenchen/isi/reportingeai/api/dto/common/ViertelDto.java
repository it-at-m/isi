package de.muenchen.isi.reportingeai.api.dto.common;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class ViertelDto {

    private String nummer;

    private BigDecimal flaecheQm;

    private MultiPolygonGeometryDto multiPolygon;
}
