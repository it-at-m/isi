package de.muenchen.isi.reportingeai.api.dto;

import java.math.BigDecimal;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class BaurateDto extends BaseEntityDto {

    private Integer jahr;

    private Integer weGeplant;

    private BigDecimal gfWohnenGeplant;

    private FoerdermixDto foerdermix;
}
