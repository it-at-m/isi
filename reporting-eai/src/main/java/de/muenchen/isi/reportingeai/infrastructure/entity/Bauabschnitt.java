package de.muenchen.isi.reportingeai.infrastructure.entity;

import de.muenchen.isi.reportingeai.api.dto.BaseEntityDto;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class Bauabschnitt extends BaseEntityDto {

    private String bezeichnung;

    private List<Baugebiet> baugebiete;

    private Boolean technical;
}
