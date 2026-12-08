package de.muenchen.isi.geodataeai.api.dto.geometry;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import io.swagger.v3.oas.annotations.media.DiscriminatorMapping;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type", visible = true)
@JsonSubTypes(
    {
            @JsonSubTypes.Type(value = MultiPolygonGeometryDto.class, name = "MultiPolygon"),
            @JsonSubTypes.Type(value = PointGeometryDto.class, name = "Point"),
    }
)
@Schema(
        description = "GeometryDto",
        discriminatorProperty = "type",
        discriminatorMapping = {
                @DiscriminatorMapping(value = "MultiPolygon", schema = MultiPolygonGeometryDto.class),
                @DiscriminatorMapping(value = "Point", schema = PointGeometryDto.class),
        }
)
@Data
public abstract class GeometryDto {

    @Schema(description = "Definiert den Geometrietyp in der Ausprägung als Multipolygon oder als Point.")
    @NotEmpty private String type;
}
