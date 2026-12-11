package de.muenchen.isi.reportingeai.domain.model;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class PersonenProJahrModel {

    private String jahr; // JJJJ

    private BigDecimal anzahlPersonenGesamt;
}
