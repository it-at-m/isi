package de.muenchen.isi.reportingeai.domain.model.bauratendatei;

import de.muenchen.isi.reportingeai.api.dto.BaseEntityDto;
import de.muenchen.isi.reportingeai.domain.model.WohneinheitenProFoerderartProJahrModel;
import java.util.List;
import java.util.Set;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class BauratendateiInputModel extends BaseEntityDto {

    private Set<String> grundschulsprengel;

    private Set<String> mittelschulsprengel;

    private Set<String> viertel;

    private List<WohneinheitenProFoerderartProJahrModel> wohneinheiten;
}
