package com.writerbubble.draftcircle.validators;

import com.writerbubble.draftcircle.annotations.MinimumAge;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;

/**
 * Field validator constraining an input date above a certain age.
 */
public class MinimumAgeValidator implements ConstraintValidator<MinimumAge, LocalDate> {

    private static Clock clock = Clock.systemDefaultZone(); // Default
    private int minAge;

    public static void setClock(Clock clock) {
        MinimumAgeValidator.clock = clock;
    }

    @Override
    public void initialize(MinimumAge constraintAnnotation) {
        this.minAge = constraintAnnotation.value();
    }

    @Override
    public boolean isValid(LocalDate dob, ConstraintValidatorContext context) {
        if (dob == null) return true;
        LocalDate today = LocalDate.now(clock);
        return Period.between(dob, today).getYears() >= minAge;
    }
}

