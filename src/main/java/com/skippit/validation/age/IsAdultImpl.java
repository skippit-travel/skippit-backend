package com.skippit.validation.age;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.time.LocalDate;
import java.time.Period;

/**
 * @author TnT
 */
class IsAdultImpl implements ConstraintValidator<IsAdult, LocalDate> {

    @Override
    public void initialize(IsAdult constraintAnnotation) {}

    @Override
    public boolean isValid(LocalDate dob, ConstraintValidatorContext context) {
        if (dob == null) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("null")
                    .addConstraintViolation();
            return false;
        }

        LocalDate now = LocalDate.now();
        int age = Period.between(dob, now).getYears();
        if (age < 18) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("not.adult")
                    .addConstraintViolation();
            return false;
        }

        return true;
    }
}