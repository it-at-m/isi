package de.muenchen.isi.geodataeai.infrastructure.entity.geometry;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Data;

@Data
@JsonTypeInfo(use = JsonTypeInfo.Id.DEDUCTION)
@JsonSubTypes({ @JsonSubTypes.Type(ArcgisPoint.class), @JsonSubTypes.Type(ArcgisRings.class) })
public abstract class ArcgisGeometry {
}
