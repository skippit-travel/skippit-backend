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

        if (birth == null) {
            context
                    .buildConstraintViolationWithTemplate("validation.error.birthday.null")
                    .addConstraintViolation();
            return false;
        }

        var now = LocalDate.now();
        var maxBirth = now.minusYears(18);
        if (!maxBirth.isAfter(birth)) {
            context
                    .buildConstraintViolationWithTemplate("validation.error.not.adult")
                    .addConstraintViolation();
            return false;
        }
        return true;
    }
}