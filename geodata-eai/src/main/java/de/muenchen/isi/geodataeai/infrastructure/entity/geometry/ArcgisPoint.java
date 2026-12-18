package de.muenchen.isi.geodataeai.infrastructure.entity.geometry;

import java.math.BigDecimal;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ArcgisPoint extends ArcgisGeometry {

    private BigDecimal x;

    private BigDecimal y;
}
