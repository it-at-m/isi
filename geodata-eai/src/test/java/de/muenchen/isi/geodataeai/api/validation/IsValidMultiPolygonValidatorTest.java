package de.muenchen.isi.geodataeai.api.validation;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

import de.muenchen.isi.geodataeai.api.dto.geometry.MultiPolygonGeometryDto;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class IsValidMultiPolygonValidatorTest {

    private IsValidMultiPolygonValidator isValidMultiPolygonValidator;

    @BeforeEach
    void beforeEach() throws IllegalAccessException {
        this.isValidMultiPolygonValidator = new IsValidMultiPolygonValidator();
    }

    @Test
    void isValid() {
        final MultiPolygonGeometryDto multiPolygonGeometryDto = new MultiPolygonGeometryDto();
        this.isValidMultiPolygonValidator.isValid(multiPolygonGeometryDto, null);
        assertThat(this.isValidMultiPolygonValidator.isValid(multiPolygonGeometryDto, null), is(false));

        multiPolygonGeometryDto.setType("other");
        assertThat(this.isValidMultiPolygonValidator.isValid(multiPolygonGeometryDto, null), is(false));

        multiPolygonGeometryDto.setType("Multipolygon");
        assertThat(this.isValidMultiPolygonValidator.isValid(multiPolygonGeometryDto, null), is(false));

        multiPolygonGeometryDto.setType("MultiPolygon");
        multiPolygonGeometryDto.setCoordinates(new ArrayList<>());
        assertThat(this.isValidMultiPolygonValidator.isValid(multiPolygonGeometryDto, null), is(false));

        List<List<List<List<BigDecimal>>>> multipolygon = List.of(new ArrayList<>());
        multiPolygonGeometryDto.setCoordinates(multipolygon);
        assertThat(this.isValidMultiPolygonValidator.isValid(multiPolygonGeometryDto, null), is(false));

        multipolygon = List.of(List.of(new ArrayList<>()));
        multiPolygonGeometryDto.setCoordinates(multipolygon);
        assertThat(this.isValidMultiPolygonValidator.isValid(multiPolygonGeometryDto, null), is(false));

        multipolygon = List.of(List.of(List.of(List.of(BigDecimal.ONE))));
        multiPolygonGeometryDto.setCoordinates(multipolygon);
        assertThat(this.isValidMultiPolygonValidator.isValid(multiPolygonGeometryDto, null), is(false));

        multipolygon = List.of(List.of(List.of(List.of(BigDecimal.ONE, BigDecimal.TEN))));
        multiPolygonGeometryDto.setCoordinates(multipolygon);
        assertThat(this.isValidMultiPolygonValidator.isValid(multiPolygonGeometryDto, null), is(false));

        multipolygon = List.of(
                List.of(List.of(List.of(BigDecimal.ONE, BigDecimal.TEN), List.of(BigDecimal.ONE, BigDecimal.TEN))));
        multiPolygonGeometryDto.setCoordinates(multipolygon);
        assertThat(this.isValidMultiPolygonValidator.isValid(multiPolygonGeometryDto, null), is(false));

        multipolygon = List.of(
                List.of(
                        List.of(
                                List.of(BigDecimal.ONE, BigDecimal.TEN),
                                List.of(BigDecimal.ONE, BigDecimal.TEN),
                                List.of(BigDecimal.ONE, BigDecimal.TEN))));
        multiPolygonGeometryDto.setCoordinates(multipolygon);
        assertThat(this.isValidMultiPolygonValidator.isValid(multiPolygonGeometryDto, null), is(false));

        multipolygon = List.of(
                List.of(
                        List.of(
                                List.of(BigDecimal.ONE, BigDecimal.TEN),
                                List.of(BigDecimal.ONE, BigDecimal.TEN),
                                List.of(BigDecimal.ONE, BigDecimal.TEN),
                                List.of(BigDecimal.ONE, BigDecimal.TEN))));
        multiPolygonGeometryDto.setCoordinates(multipolygon);
        assertThat(this.isValidMultiPolygonValidator.isValid(multiPolygonGeometryDto, null), is(true));
    }
}
