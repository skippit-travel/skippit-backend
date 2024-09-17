package com.skippit.validation.constraints;

import org.apache.commons.validator.routines.IBANValidator;
import org.apache.commons.validator.routines.checkdigit.IBANCheckDigit;
import org.springframework.util.StringUtils;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class IbanValidationImpl implements ConstraintValidator<IbanValidation, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        IBANValidator ibanValidator = new IBANValidator();
        IBANCheckDigit ibanCheckDigit = new IBANCheckDigit();
        String valueTrimmed = StringUtils.trimAllWhitespace(value);
        return ibanValidator.isValid(valueTrimmed) && ibanCheckDigit.isValid(valueTrimmed);
    }
}
