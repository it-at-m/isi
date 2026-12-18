package de.muenchen.isi.reportingeai.api.dto;

import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class BauabschnittDto extends BaseEntityDto {

    private String bezeichnung;

    private List<BaugebietDto> baugebiete;

    private Boolean technical;
}
