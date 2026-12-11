/*
 * Copyright (c): it@M - Dienstleister für Informations- und Telekommunikationstechnik
 * der Landeshauptstadt München, 2022
 */
package de.muenchen.isi.reportingeai.api.dto;

import de.muenchen.isi.reportingeai.api.dto.bauratendatei.BauratendateiInputDto;
import de.muenchen.isi.reportingeai.api.dto.common.SobonBerechnungDto;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class AbfragevarianteWeiteresVerfahrenDto extends AbfragevarianteDto {

    private LocalDate satzungsbeschluss;

    private List<String> wesentlicheRechtsgrundlage;

    private String wesentlicheRechtsgrundlageFreieEingabe;

    private String wesentlicheRechtsgrundlageAngabenZurBefreiung;

    private Integer realisierungVon;

    // Geschossfläche Wohnen

    private BigDecimal gfWohnenGesamt;

    private BigDecimal gfWohnenBaurechtlichGenehmigt;

    private BigDecimal gfWohnenBaurechtlichFestgesetzt;

    private BigDecimal gfWohnenSobonUrsaechlich;

    private BigDecimal gfWohnenBestandswohnbaurecht;

    private Boolean gfWohnenSonderwohnformen;

    private BigDecimal gfWohnenStudentischesWohnen;

    private BigDecimal gfWohnenSeniorinnenWohnen;

    private BigDecimal gfWohnenWeiteresNichtInfrastrukturrelevantesWohnen;

    // Anzahl Wohneinheiten

    private Integer weGesamt;

    private Integer weBaurechtlichGenehmigt;

    private Integer weBaurechtlichFestgesetzt;

    private Boolean weSonderwohnformen;

    private Integer weStudentischesWohnen;

    private Integer weSeniorinnenWohnen;

    private Integer weWeiteresNichtInfrastrukturrelevantesWohnen;

    private String sobonOrientierungswertJahrPlanungsursaechlich;

    private SobonBerechnungDto sobonBerechnung;

    private LocalDate stammdatenGueltigAb;

    private String anmerkung;

    private Boolean hasBauratendateiInput;

    private String anmerkungBauratendateiInput;

    private String anmerkungFachreferate;

    private List<BauratendateiInputDto> bauratendateiInput;

    private List<BauabschnittDto> bauabschnitte;
}
