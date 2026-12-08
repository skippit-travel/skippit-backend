package com.skippit.validation.constraints;

import com.skippit.dto.base.BaseModelDto;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

class HasIdImpl implements ConstraintValidator<HasId, BaseModelDto> {
    @Override
    public boolean isValid(BaseModelDto dto, ConstraintValidatorContext context) {
        return dto != null && dto.getId() != null;
    }
}
