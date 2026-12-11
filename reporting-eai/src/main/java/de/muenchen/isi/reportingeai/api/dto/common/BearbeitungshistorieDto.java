package de.muenchen.isi.reportingeai.api.dto.common;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class BearbeitungshistorieDto {

    private String zielStatus;

    @Schema(type = "string", description = "Zeitpunkt ohne Offset, Format: yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime zeitpunkt;

    private BearbeitendePersonDto bearbeitendePerson;
}
