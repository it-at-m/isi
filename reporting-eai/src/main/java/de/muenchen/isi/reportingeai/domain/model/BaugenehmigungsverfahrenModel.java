package de.muenchen.isi.reportingeai.domain.model;

import de.muenchen.isi.reportingeai.domain.model.common.AdresseModel;
import de.muenchen.isi.reportingeai.domain.model.common.VerortungMultiPolygonModel;
import java.time.LocalDate;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class BaugenehmigungsverfahrenModel extends AbfrageModel {

    private String aktenzeichenProLbk;

    private String bebauungsplannummer;

    private String verfahrensstand;

    private String verfahrensstandFreieEingabe;

    private AdresseModel adresse;

    private VerortungMultiPolygonModel verortung;

    private LocalDate fristBearbeitung;

    private List<AbfragevarianteBaugenehmigungsverfahrenModel> abfragevariantenBaugenehmigungsverfahren;

    private List<AbfragevarianteBaugenehmigungsverfahrenModel> abfragevariantenSachbearbeitungBaugenehmigungsverfahren;
}
