/*
 * Copyright (c): it@M - Dienstleister für Informations- und Telekommunikationstechnik
 * der Landeshauptstadt München, 2022
 */
package de.muenchen.isi.reportingeai.infrastructure.entity.enums;

import de.muenchen.isi.reportingeai.infrastructure.entity.Abfrage;
import jakarta.persistence.DiscriminatorValue;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public enum ArtAbfrage {
    UNSPECIFIED,

    BAULEITPLANVERFAHREN,

    BAUGENEHMIGUNGSVERFAHREN,

    WEITERES_VERFAHREN;

    /**
     * Werden in den Entitäten der {@link Abfrage} als {@link DiscriminatorValue} verwendet.
     */
    public static class Values {

        public static final String BAULEITPLANVERFAHREN = "BAULEITPLANVERFAHREN";

        public static final String BAUGENEHMIGUNGSVERFAHREN = "BAUGENEHMIGUNGSVERFAHREN";

        public static final String WEITERES_VERFAHREN = "WEITERES_VERFAHREN";
    }
}
