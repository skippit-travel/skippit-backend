package com.skippit.validation.constraints;

import com.skippit.model.base.Translation;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.util.StringUtils;

class HasEnglishTextImpl implements ConstraintValidator<HasEnglishText, Translation> {
    @Override
    public boolean isValid(Translation translation, ConstraintValidatorContext context) {
        return translation != null && StringUtils.hasText(translation.getTextEN());
    }
}
