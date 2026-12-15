package de.muenchen.isi.domain.model;

import java.math.BigDecimal;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class BaurateModel extends BaseEntityModel {

    private Integer jahr; // JJJJ

    private Integer weGeplant;

    private BigDecimal gfWohnenGeplant;

    private FoerdermixModel foerdermix;
}
