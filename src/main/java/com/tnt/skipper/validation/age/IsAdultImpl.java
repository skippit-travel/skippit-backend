package com.tnt.skipper.validation.age;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.time.LocalDate;

/**
 * @author TnT
 */
class IsAdultImpl implements ConstraintValidator<IsAdult, LocalDate> {

    @Override
    public void initialize(IsAdult constraintAnnotation) {}

    @Override
    public boolean isValid(LocalDate birth, ConstraintValidatorContext context) {
        if (birth == null) return false;
        var now = LocalDate.now();
        var maxBirth = now.minusYears(18);
        return maxBirth.isAfter(birth);
    }
}