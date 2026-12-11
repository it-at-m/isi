package de.muenchen.isi.reportingeai.api.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class PersonenProJahrDto {

    private String jahr; // JJJJ

    private BigDecimal anzahlPersonenGesamt;
}
