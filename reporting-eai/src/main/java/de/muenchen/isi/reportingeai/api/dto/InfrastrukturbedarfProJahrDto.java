package de.muenchen.isi.reportingeai.api.dto;

import java.math.BigDecimal;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class InfrastrukturbedarfProJahrDto extends PersonenProJahrDto {

    private BigDecimal anzahlPersonenZuVersorgen;

    private BigDecimal anzahlGruppen;
}
