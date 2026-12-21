package de.muenchen.isi.reportingeai.infrastructure.entity;

import de.muenchen.isi.reportingeai.infrastructure.entity.common.Adresse;
import de.muenchen.isi.reportingeai.infrastructure.entity.common.Bearbeitungshistorie;
import de.muenchen.isi.reportingeai.infrastructure.entity.common.VerortungMultiPolygon;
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
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@Table(
        indexes = { @Index(name = "index_abfrage_id_art_abfrage", columnList = "abfrageId, artAbfrage") },
        uniqueConstraints = {
                @UniqueConstraint(name = "constraint_abfrage_id_art_abfrage", columnNames = { "abfrageId", "artAbfrage" }),
        }
)
public class Abfrage extends BaseEntity {

    @Column(length = 36)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private UUID abfrageId;

    @Column
    @Enumerated(EnumType.STRING)
    private ArtAbfrage artAbfrage;

    @Column
    private String name;

    @Column
    private String statusAbfrage;

    @Column(length = 2000)
    private String anmerkung;

    @Column(length = 36)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private UUID bauvorhabenId;

    @Column
    private String sub;

    @Column(length = 8000)
    private String linkEakte;

    @Column
    private String aktenzeichenProLbk;

    @Column
    private String bebauungsplannummer;

    @Column
    private String sobonRelevant;

    @Column
    private String sobonJahr;

    @Column
    private String verfahrensstand;

    @Column(length = 1000)
    private String verfahrensstandFreieEingabe;

    @Embedded
    private Adresse adresse;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private VerortungMultiPolygon verortung;

    @Column
    private LocalDate fristBearbeitung;

    @Column
    private String mitzeichnungBeschlussentwurf;

    @OneToMany(cascade = { CascadeType.ALL }, orphanRemoval = true)
    @JoinColumn(name = "abfrage_fk", referencedColumnName = "id")
    private List<Abfragevariante> abfragevarianten;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<Bearbeitungshistorie> bearbeitungshistorie;
}
