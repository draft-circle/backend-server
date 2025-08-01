package com.writerbubble.draftcircle.annotations;

import com.writerbubble.draftcircle.validators.MinimumAgeValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Annotation that checks the minimum age of the registered user.
 */
@Documented
@Constraint(validatedBy = MinimumAgeValidator.class)
@Target({ ElementType.FIELD })
@Retention(RetentionPolicy.RUNTIME)
public @interface MinimumAge {
    String message() default "User must be at least {value} years old";
    int value(); // age in years
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
