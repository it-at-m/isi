package de.muenchen.isi.reportingeai.domain.model;

import java.util.List;
import lombok.Data;

@Data
public class FoerdermixModel {

    private String bezeichnungJahr;

    private String bezeichnung;

    private List<FoerderartModel> foerderarten;
}
