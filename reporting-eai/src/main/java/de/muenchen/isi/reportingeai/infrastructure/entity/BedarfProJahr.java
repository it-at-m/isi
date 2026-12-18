package de.muenchen.isi.reportingeai.infrastructure.entity;

import de.muenchen.isi.reportingeai.infrastructure.entity.enums.ArtBedarf;
import de.muenchen.isi.reportingeai.infrastructure.entity.enums.Ursaechlichkeit;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Entity
@Table(
        indexes = { @Index(name = "index_bedarf_abfragevariante_fk", columnList = "abfragevariante_fk") },
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "constraint_abfragevariante_fk_ursaechlichkeit_art_bedarf_jahr",
                        columnNames = { "abfragevariante_fk", "ursaechlichkeit", "artBedarf", "jahr" }
                ),
        }
)
public class BedarfProJahr extends BaseEntity {

    @Column
    @Enumerated(EnumType.STRING)
    private Ursaechlichkeit ursaechlichkeit;

    @Column
    @Enumerated(EnumType.STRING)
    private ArtBedarf artBedarf;

    @Column
    private String jahr; // JJJJ

    @Column(precision = 30, scale = 15)
    private BigDecimal anzahlPersonenGesamt;

    @Column(precision = 30, scale = 15)
    private BigDecimal anzahlPersonenZuVersorgen;

    @Column(precision = 30, scale = 15)
    private BigDecimal anzahlGruppen;
}
