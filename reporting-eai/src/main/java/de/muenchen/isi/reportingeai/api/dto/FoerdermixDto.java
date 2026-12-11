/*
 * Copyright (c): it@M - Dienstleister für Informations- und Telekommunikationstechnik
 * der Landeshauptstadt München, 2022
 */
package de.muenchen.isi.reportingeai.api.dto;

import java.util.List;
import lombok.Data;

@Data
public class FoerdermixDto {

    private String bezeichnungJahr;

    private String bezeichnung;

    private List<FoerderartDto> foerderarten;
}
