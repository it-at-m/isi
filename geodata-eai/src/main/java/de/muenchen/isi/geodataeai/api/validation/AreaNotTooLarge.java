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
@Constraint(validatedBy = AreaNotTooLargeValidator.class)
@Documented
public @interface AreaNotTooLarge {
    String message() default "Die maximal erlaubte Fläche gemessen in Quadratkilometer ist überschritten.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    /**
     * @return die maximal erlaubte Flächengröße in km². Default ist {@link Integer#MAX_VALUE}
     */
    int maxAreaSquareKilometre() default Integer.MAX_VALUE;
}
