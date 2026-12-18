package de.muenchen.isi.reportingeai.infrastructure.entity.common;

import java.util.Set;
import lombok.Data;

@Data
public abstract class Verortung {

    private Set<Stadtbezirk> stadtbezirke;

    private Set<Bezirksteil> bezirksteile;

    private Set<Viertel> viertel;

    private Set<Gemarkung> gemarkungen;

    private Set<Kitaplanungsbereich> kitaplanungsbereiche;

    private Set<Grundschulsprengel> grundschulsprengel;

    private Set<Mittelschulsprengel> mittelschulsprengel;
}
