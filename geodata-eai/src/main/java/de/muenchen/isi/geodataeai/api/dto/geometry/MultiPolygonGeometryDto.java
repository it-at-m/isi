package de.muenchen.isi.geodataeai.api.dto.geometry;

import de.muenchen.isi.geodataeai.api.validation.IsValidMultiPolygon;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@IsValidMultiPolygon
@Schema(description = "Die GEOJSON-Repräsentation des Multipolygons.")
public class MultiPolygonGeometryDto extends GeometryDto {

    @Schema(
            description = "Die Koordinaten im Standard EPSG:4326 (WGS84) als lineare Ringe. " +
                    "Die erste Listendimension beinhaltet die einzelnen Polygone. " +
                    "Die zweite Listendimension beinhaltet die linearen Ringe des Polygons. " +
                    "Der erste lineare Ring entspricht der äußeren Hülle des Polygons. " +
                    "Die folgenden linearen Ringe repräsentieren die Löcher im Polygon. " +
                    "Die dritte Listendimension beinhaltet die Punktkoordinaten im Standard EPSG:4326 (WGS84). " +
                    "Die vierte Listendimension stellt eine Punktkoordinate dar. " +
                    "Die durch die Liste repräsentierte Punktkoordinate muss der Länge 2 entsprechen und somit einen X und einen Y-Abschnitt besitzen. " +
                    "Jeder lineare Ring wird als eine Reihe von Punkten dargestellt. " +
                    "Der erste Punkt eines jeden Rings ist immer derselbe wie der letzte Punkt. " +
                    "Jeder Punkt in einem Ring wird als Zahlenfeld dargestellt. " +
                    "Äußere Ringe sind als Polygonhülle im Uhrzeigersinn orientiert, während Löcher gegen den Uhrzeigersinn orientiert sind. " +
                    "Ringe können sich an einem Scheitelpunkt berühren oder sich selbst an einem Scheitelpunkt berühren, aber es sollte keine anderen Schnittpunkte geben. "
                    +
                    "Die von den Diensten zurückgegebenen Polygone sind topologisch einfach. "
    )
    private List<List<List<List<BigDecimal>>>> coordinates;
}
