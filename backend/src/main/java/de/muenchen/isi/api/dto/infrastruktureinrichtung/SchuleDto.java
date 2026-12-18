package de.muenchen.isi.api.dto.infrastruktureinrichtung;

import de.muenchen.isi.infrastructure.entity.enums.lookup.Einrichtungstraeger;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SchuleDto {

    @NotNull private Integer anzahlKlassen;

    @NotNull private Integer anzahlPlaetze;

    private Einrichtungstraeger einrichtungstraeger;
}
