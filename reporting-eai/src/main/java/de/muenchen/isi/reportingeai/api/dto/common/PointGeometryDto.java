package de.muenchen.isi.reportingeai.api.dto.common;

import java.math.BigDecimal;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class PointGeometryDto extends GeometryDto {

    private List<BigDecimal> coordinates;
}
