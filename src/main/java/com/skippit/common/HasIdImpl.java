package com.skippit.common;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

class HasIdImpl implements ConstraintValidator<HasId, EntityRef> {
    @Override
    public boolean isValid(EntityRef ref, ConstraintValidatorContext context) {
        return ref != null && ref.id() != null;
    }
}
