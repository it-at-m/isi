package de.muenchen.isi.geodataeai.api.validation;

import de.muenchen.isi.geodataeai.api.mapper.RequestApiMapperImpl;
import de.muenchen.isi.geodataeai.domain.exception.GeometryOperationFailedException;
import de.muenchen.isi.geodataeai.domain.service.GeometryOperationService;
import java.math.BigDecimal;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AreaNotTooLargeValidatorTest {

    private AreaNotTooLargeValidator areaNotTooLargeValidator;

    @Mock
    private GeometryOperationService geometryOperationService;

    @BeforeEach
    void beforeEach() throws IllegalAccessException {
        this.areaNotTooLargeValidator = new AreaNotTooLargeValidator(
                this.geometryOperationService,
                new RequestApiMapperImpl());
        FieldUtils.writeField(this.areaNotTooLargeValidator, "maxAreaSquareKilometre", BigDecimal.valueOf(100), true);
        Mockito.reset(this.geometryOperationService);
    }

    @Test
    void isValid() throws GeometryOperationFailedException {
    }
}
