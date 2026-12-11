package de.muenchen.isi.geodataeai.api.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ ElementType.TYPE, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = IsValidMultiPolygonValidator.class)
@Documented
public @interface IsValidMultiPolygon {
    String message() default "Es handelt sich nicht um ein GeoJSON MultiPolygon.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
