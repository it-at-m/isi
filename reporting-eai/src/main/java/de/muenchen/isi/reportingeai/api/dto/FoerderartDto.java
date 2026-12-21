package de.muenchen.isi.reportingeai.api.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class FoerderartDto {

    private String bezeichnung;

    private BigDecimal anteilProzent;
}
