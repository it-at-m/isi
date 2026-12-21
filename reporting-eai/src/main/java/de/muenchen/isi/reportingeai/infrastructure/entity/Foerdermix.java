package de.muenchen.isi.reportingeai.infrastructure.entity;

import java.util.List;
import lombok.Data;

@Data
public class Foerdermix {

    private String bezeichnungJahr;

    private String bezeichnung;

    private List<Foerderart> foerderarten;
}
