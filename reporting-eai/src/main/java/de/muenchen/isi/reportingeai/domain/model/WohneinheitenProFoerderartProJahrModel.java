package de.muenchen.isi.reportingeai.domain.model;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class WohneinheitenProFoerderartProJahrModel {

    private String foerderart;

    private String jahr;

    private BigDecimal wohneinheiten;
}
