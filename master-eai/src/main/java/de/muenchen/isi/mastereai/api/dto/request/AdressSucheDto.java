package de.muenchen.isi.mastereai.api.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.validation.annotation.Validated;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Validated
@Schema(description = "Kriterien für die Adress-Suche")
public class AdressSucheDto {

    @Schema(description = "Suchtext mit Adressteilen.")
    @NotBlank
    private String query;

    @Schema(description = "Seitennummer (optional, default = 0)")
    private Integer page;

    @Schema(description = "Seitengröße. Anzahl maximal angezeigter Ergebnisse pro Seite (optional, default = 20)")
    private Integer pagesize;
}
