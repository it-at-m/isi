package de.muenchen.isi.reportingeai.api.dto.common;

import java.util.Set;
import lombok.Data;

@Data
public abstract class VerortungDto {

    private Set<StadtbezirkDto> stadtbezirke;

    private Set<BezirksteilDto> bezirksteile;

    private Set<ViertelDto> viertel;

    private Set<GemarkungDto> gemarkungen;

    private Set<KitaplanungsbereichDto> kitaplanungsbereiche;

    private Set<GrundschulsprengelDto> grundschulsprengel;

    private Set<MittelschulsprengelDto> mittelschulsprengel;
}
