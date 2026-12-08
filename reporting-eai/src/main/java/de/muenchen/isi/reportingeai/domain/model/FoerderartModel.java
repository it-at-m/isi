package de.muenchen.isi.reportingeai.domain.model;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class FoerderartModel {

    private String bezeichnung;

    private BigDecimal anteilProzent;
}
