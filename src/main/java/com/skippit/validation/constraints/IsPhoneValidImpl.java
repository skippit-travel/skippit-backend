package com.skippit.validation.constraints;

import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber;
import com.skippit.dto.product.crew.PhoneDto;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.util.StringUtils;

/**
 * @author TnT
 */
class IsPhoneValidImpl implements ConstraintValidator<IsPhoneValid, PhoneDto> {

    @Override
    public boolean isValid(PhoneDto phone, ConstraintValidatorContext context) {
        if (phone == null || !StringUtils.hasText(phone.getRawValue())) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("null")
                    .addConstraintViolation();
            return false;
        }

        if (!StringUtils.hasText(phone.getDialCode())) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("dialCode.null")
                    .addConstraintViolation();
            return false;
        }

        PhoneNumberUtil phoneUtil = PhoneNumberUtil.getInstance();
        String countryCode = phone.getDialCode().replace("+", "");
        try {
            String regionCode = phoneUtil.getRegionCodeForCountryCode(Integer.parseInt(countryCode));
            Phonenumber.PhoneNumber pn = phoneUtil.parse(phone.getRawValue(), regionCode);
            return phoneUtil.isValidNumberForRegion(pn, regionCode);
        } catch (NumberParseException | NumberFormatException e) {
            return false;
        }
    }
}