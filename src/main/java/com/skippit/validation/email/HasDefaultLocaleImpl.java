package com.skippit.validation.email;

import com.skippit.dto.email.EmailTranslationDto;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * @author TnT
 */
class HasDefaultLocaleImpl implements ConstraintValidator<HasDefaultLocale, Map<Locale, EmailTranslationDto>> {

    @Override
    public void initialize(HasDefaultLocale constraintAnnotation) {}

    @Override
    public boolean isValid(Map<Locale, EmailTranslationDto> translations, ConstraintValidatorContext context) {
        return Optional.ofNullable(translations).map(translation -> translation.get(Locale.ENGLISH)).orElse(null) != null;
    }
}