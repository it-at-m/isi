package de.muenchen.isi.geodataeai.api.validation;

import de.muenchen.isi.geodataeai.api.dto.geometry.MultiPolygonGeometryDto;
import de.muenchen.isi.geodataeai.api.mapper.RequestApiMapper;
import de.muenchen.isi.geodataeai.domain.exception.GeometryOperationFailedException;
import de.muenchen.isi.geodataeai.domain.service.GeometryOperationService;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Component;

@Component
public class AreaNotTooLargeValidator implements ConstraintValidator<AreaNotTooLarge, MultiPolygonGeometryDto> {

    private static final BigDecimal SQUARE_METER_PER_SQUARE_KILOMETRE = BigDecimal.valueOf(1000000L);

    private final GeometryOperationService geometryOperationService;

    private final RequestApiMapper requestApiMapper;

    private BigDecimal maxAreaSquareKilometre;

    public AreaNotTooLargeValidator(
        final GeometryOperationService geometryOperationService,
        final RequestApiMapper requestApiMapper
    ) {
        this.geometryOperationService = geometryOperationService;
        this.requestApiMapper = requestApiMapper;
    }

    @Override
    public void initialize(final AreaNotTooLarge constraintAnnotation) {
        this.maxAreaSquareKilometre = BigDecimal.valueOf(constraintAnnotation.maxAreaSquareKilometre());
    }

    /**
     * Prüft ob das durch die Vertices in {@link MultiPolygonGeometryDto} definierte Multipolygon kleiner oder gleich
     * der maximal erlaubten Fläche ist.
     *
     * @param value   als Vertices welche das Polygon definieren.
     * @param context in welchem die Validierung stattfindet.
     * @return true, falls die erlaubte Fläche nicht überschritten wird. Andernfall false.
     */
    @Override
    public boolean isValid(final MultiPolygonGeometryDto value, final ConstraintValidatorContext context) {
        try {
            final var multiPolygonGeometryModel = this.requestApiMapper.dto2Model(value);
            final var calulatedAreaInSquareMeter = this.geometryOperationService.calculateMultiPolygonArea(
                multiPolygonGeometryModel
            );
            final var calulatedAreaInSquareKilometre = BigDecimal.valueOf(
                calulatedAreaInSquareMeter.doubleValue()
            ).divide(SQUARE_METER_PER_SQUARE_KILOMETRE, 6, RoundingMode.HALF_UP);
            return calulatedAreaInSquareKilometre.compareTo(this.maxAreaSquareKilometre) < 1;
        } catch (final GeometryOperationFailedException exception) {
            return false;
        }
    }
}
