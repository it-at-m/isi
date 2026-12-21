package de.muenchen.isi.reportingeai.domain.model;

import de.muenchen.isi.reportingeai.api.dto.BaseEntityDto;
import java.math.BigDecimal;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class BaugebietModel extends BaseEntityDto {

    private String bezeichnung;

    private String artBaulicheNutzung;

    private String artBaulicheNutzungFreieEingabe;

    private Integer realisierungVon;

    private BigDecimal gfWohnenGeplant;

    private BigDecimal gfWohnenBaurechtlichGenehmigt;

    private BigDecimal gfWohnenBaurechtlichFestgesetzt;

    private Integer weGeplant;

    private Integer weBaurechtlichGenehmigt;

    private Integer weBaurechtlichFestgesetzt;

    private List<BaurateModel> bauraten;

    private Boolean technical;
}
