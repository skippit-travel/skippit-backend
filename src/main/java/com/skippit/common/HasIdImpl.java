package com.skippit.common;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

class HasIdImpl implements ConstraintValidator<HasId, BaseModelDto> {
    @Override
    public boolean isValid(BaseModelDto dto, ConstraintValidatorContext context) {
        return dto != null && dto.getId() != null;
    }
}
