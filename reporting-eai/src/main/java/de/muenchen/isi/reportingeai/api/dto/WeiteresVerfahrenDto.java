package de.muenchen.isi.reportingeai.api.dto;

import de.muenchen.isi.reportingeai.api.dto.common.AdresseDto;
import de.muenchen.isi.reportingeai.api.dto.common.VerortungMultiPolygonDto;
import java.time.LocalDate;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class WeiteresVerfahrenDto extends AbfrageDto {

    private String aktenzeichenProLbk;

    private String bebauungsplannummer;

    private String sobonRelevant;

    private String sobonJahr;

    private String verfahrensstand;

    private String verfahrensstandFreieEingabe;

    private AdresseDto adresse;

    private VerortungMultiPolygonDto verortung;

    private LocalDate fristBearbeitung;

    private String mitzeichnungBeschlussentwurf;

    private List<AbfragevarianteWeiteresVerfahrenDto> abfragevariantenWeiteresVerfahren;

    private List<AbfragevarianteWeiteresVerfahrenDto> abfragevariantenSachbearbeitungWeiteresVerfahren;
}
