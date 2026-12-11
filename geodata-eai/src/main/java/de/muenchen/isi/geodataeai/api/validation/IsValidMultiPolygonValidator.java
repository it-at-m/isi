package de.muenchen.isi.geodataeai.api.validation;

import de.muenchen.isi.geodataeai.api.dto.geometry.MultiPolygonGeometryDto;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

@Component
public class IsValidMultiPolygonValidator implements ConstraintValidator<IsValidMultiPolygon, MultiPolygonGeometryDto> {

    private static final String TYPE_MULTIPOLYGON = "MultiPolygon";

    @Override
    public boolean isValid(final MultiPolygonGeometryDto value, final ConstraintValidatorContext context) {
        boolean isValid = StringUtils.equals(TYPE_MULTIPOLYGON, value.getType());
        isValid = isValid &&
                CollectionUtils.isNotEmpty(value.getCoordinates()) &&
                value
                        .getCoordinates()
                        .stream()
                        .map(polygons -> {
                            return (CollectionUtils.isNotEmpty(polygons) &&
                                    polygons
                                            .stream()
                                            .map(polygon -> {
                                                return (CollectionUtils.isNotEmpty(polygon) &&
                                                // Ein linearer Ring eines Polygons benötigt mindestens 4 Vertices.
                                                        polygon.size() > 3 &&
                                                        polygon
                                                                .stream()
                                                                .map(latLng -> {
                                                                    return CollectionUtils.isNotEmpty(latLng) && latLng.size() == 2;
                                                                })
                                                                .reduce(Boolean::logicalAnd)
                                                                .orElse(false));
                                            })
                                            .reduce(Boolean::logicalAnd)
                                            .orElse(false));
                        })
                        .reduce(Boolean::logicalAnd)
                        .orElse(false);
        return isValid;
    }
}
