package de.muenchen.isi.domain.model;

import java.util.List;
import lombok.Data;

@Data
public class FoerdermixModel {

    private String bezeichnungJahr;

    private String bezeichnung;

    private List<FoerderartModel> foerderarten;
}
