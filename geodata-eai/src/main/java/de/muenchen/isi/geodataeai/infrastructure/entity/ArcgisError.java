package de.muenchen.isi.geodataeai.infrastructure.entity;

import java.util.List;
import lombok.Data;

/**
 * Fehlerangabe des ArcGIS-FeatureServers. ArcGIS antwortet bei fehlerhaften Anfragen (z. B.
 * unbekannter Dienst oder
 * Layer, fehlendes Token) meist mit HTTP-Status 200 und liefert statt der Layer ein Objekt
 * {@code {"error": {"code": 400, "message": "...", "details": ["..."]}}}.
 */
@Data
public class ArcgisError {

    private Integer code;

    private String message;

    private List<String> details;
}
