package de.muenchen.isi.reportingeai.infrastructure.entity.common;

import de.muenchen.isi.reportingeai.api.dto.FoerdermixDto;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Data
@Embeddable
public class SobonBerechnung {

    @Column(name = "is_a_sobon_berechnung")
    private Boolean isASobonBerechnung;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private FoerdermixDto sobonFoerdermix;

    @Column
    private String sobonOrientierungswertJahrSobonUrsaechlich;
}
