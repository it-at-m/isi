package de.muenchen.isi.reportingeai.api.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class WohneinheitenProFoerderartProJahrDto {

    private String foerderart;

    private String jahr;

    private BigDecimal wohneinheiten;
}
