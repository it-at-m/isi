package de.muenchen.isi.reportingeai.api.dto.common;

import java.math.BigDecimal;
import java.util.Set;
import lombok.Data;

@Data
public class GemarkungDto {

    private BigDecimal nummer;

    private String name;

    private Set<FlurstueckDto> flurstuecke;

    private MultiPolygonGeometryDto multiPolygon;
}
