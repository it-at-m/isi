package de.muenchen.isi.reportingeai.infrastructure.entity;

import de.muenchen.isi.reportingeai.infrastructure.entity.bauratendatei.BauratendateiInput;
import de.muenchen.isi.reportingeai.infrastructure.entity.common.SobonBerechnung;
import de.muenchen.isi.reportingeai.infrastructure.entity.enums.ArtAbfrage;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(
        indexes = {
                @Index(name = "index_abfrage", columnList = "abfrage_fk"),
                @Index(
                        name = "index_abfragevariante_id_art_abfragevariante",
                        columnList = "abfragevarianteId, artAbfragevariante"
                ),
        },
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "constraint_abfrage_fk_abfragevariante_id_art_abfragevariante",
                        columnNames = { "abfrage_fk", "abfragevarianteId", "artAbfragevariante" }
                ),
        }
)
@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class Abfragevariante extends BaseEntity {

    @Column(length = 36)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private UUID abfragevarianteId;

    @Column
    @Enumerated(EnumType.STRING)
    public ArtAbfrage artAbfragevariante;

    @Column
    private Integer abfragevariantenNr;

    @Column
    private String name;

    @Column
    private LocalDate satzungsbeschluss;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<String> planart;

    @Column(length = 1000)
    private String planartFreieEingabe;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<String> wesentlicheRechtsgrundlage;

    @Column(length = 1000)
    private String wesentlicheRechtsgrundlageFreieEingabe;

    @Column(length = 1000)
    private String wesentlicheRechtsgrundlageAngabenZurBefreiung;

    @Column
    private Integer realisierungVon;

    // Geschossfläche Wohnen

    @Column(precision = 10, scale = 2)
    private BigDecimal gfWohnenGesamt;

    @Column(precision = 10, scale = 2)
    private BigDecimal gfWohnenSobonUrsaechlich;

    @Column(precision = 10, scale = 2)
    private BigDecimal gfWohnenBaurechtlichGenehmigt;

    @Column(precision = 10, scale = 2)
    private BigDecimal gfWohnenBaurechtlichFestgesetzt;

    @Column(precision = 10, scale = 2)
    private BigDecimal gfWohnenBestandswohnbaurecht;

    @Column
    private Boolean gfWohnenSonderwohnformen;

    @Column(precision = 10, scale = 2)
    private BigDecimal gfWohnenStudentischesWohnen;

    @Column(precision = 10, scale = 2)
    private BigDecimal gfWohnenSeniorinnenWohnen;

    @Column(precision = 10, scale = 2)
    private BigDecimal gfWohnenWeiteresNichtInfrastrukturrelevantesWohnen;

    // Anzahl Wohneinheiten

    @Column
    private Integer weGesamt;

    @Column
    private Integer weBaurechtlichGenehmigt;

    @Column
    private Integer weBaurechtlichFestgesetzt;

    @Column
    private Boolean weSonderwohnformen;

    @Column
    private Integer weStudentischesWohnen;

    @Column
    private Integer weSeniorinnenWohnen;

    @Column
    private Integer weWeiteresNichtInfrastrukturrelevantesWohnen;

    @Column
    private String sobonOrientierungswertJahrPlanungsursaechlich;

    @Embedded
    private SobonBerechnung sobonBerechnung;

    @Column
    private LocalDate stammdatenGueltigAb;

    @Column(length = 2000)
    private String anmerkung;

    @Column
    private Boolean hasBauratendateiInput;

    @Column(length = 2000)
    private String anmerkungBauratendateiInput;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<BauratendateiInput> bauratendateiInput;

    @Column(length = 2000)
    private String anmerkungFachreferate;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<Bauabschnitt> bauabschnitte;

    @OneToMany(cascade = { CascadeType.ALL }, orphanRemoval = true)
    @JoinColumn(name = "abfragevariante_fk", referencedColumnName = "id")
    private List<WohneinheitenProFoerderartProJahr> wohneinheiten;

    @OneToMany(cascade = { CascadeType.ALL }, orphanRemoval = true)
    @JoinColumn(name = "abfragevariante_fk", referencedColumnName = "id")
    private List<BedarfProJahr> bedarfe;
}
