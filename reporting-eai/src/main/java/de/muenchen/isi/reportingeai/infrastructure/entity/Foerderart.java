package de.muenchen.isi.reportingeai.infrastructure.entity;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class Foerderart {

    private String bezeichnung;

    private BigDecimal anteilProzent;
}
