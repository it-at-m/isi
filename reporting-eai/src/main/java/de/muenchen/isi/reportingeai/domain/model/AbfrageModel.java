package de.muenchen.isi.reportingeai.domain.model;

import de.muenchen.isi.reportingeai.domain.model.common.BearbeitungshistorieModel;
import de.muenchen.isi.reportingeai.infrastructure.entity.enums.ArtAbfrage;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public abstract class AbfrageModel extends BaseEntityModel {

    private ArtAbfrage artAbfrage;

    private String name;

    private String statusAbfrage;

    private String anmerkung;

    private UUID bauvorhabenId;

    private String sub;

    private String linkEakte;

    private List<BearbeitungshistorieModel> bearbeitungshistorie = new ArrayList<>();
}
