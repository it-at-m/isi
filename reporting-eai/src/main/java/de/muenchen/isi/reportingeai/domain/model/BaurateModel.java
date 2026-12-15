package de.muenchen.isi.reportingeai.domain.model;

import de.muenchen.isi.reportingeai.api.dto.BaseEntityDto;
import java.math.BigDecimal;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class BaurateModel extends BaseEntityDto {

    private Integer jahr;

    private Integer weGeplant;

    private BigDecimal gfWohnenGeplant;

    private FoerdermixModel foerdermix;
}
