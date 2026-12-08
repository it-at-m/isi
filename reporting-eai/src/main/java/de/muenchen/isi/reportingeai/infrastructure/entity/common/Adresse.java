/*
 * Copyright (c): it@M - Dienstleister für Informations- und Telekommunikationstechnik
 * der Landeshauptstadt München, 2022
 */
package de.muenchen.isi.reportingeai.infrastructure.entity.common;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Embeddable
public class Adresse {

    @Column
    private String plz;

    @Column
    private String ort;

    @Column
    private String strasse;

    @Column
    private String hausnummer;

    @Embedded
    private Wgs84 coordinate;

    @Embedded
    private Utm coordinateUtm;

    @Column
    private String angabeLageErgaenzendeAdressinformation;
}
