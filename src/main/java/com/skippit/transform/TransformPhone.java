package com.skippit.transform;

import com.skippit.dto.product.skipper.PhoneDto;
import com.skippit.model.product.skipper.Phone;
import org.springframework.util.StringUtils;

public class TransformPhone {
    private TransformPhone() {}

    public static Phone fromDto(PhoneDto dto) {
        if ( dto == null ) return null;
        return Phone.builder()
                .dialCode(StringUtils.trimAllWhitespace(dto.getDialCode()))
                .rawValue(StringUtils.trimAllWhitespace(dto.getRawValue()))
                .value(StringUtils.trimAllWhitespace(dto.getValue()))
                .build();
    }

    public static PhoneDto toDto(Phone ent) {
        if ( ent == null ) return null;
        return PhoneDto.builder()
                .dialCode(ent.getDialCode())
                .rawValue(ent.getRawValue())
                .value(ent.getValue())
                .build();
    }

    public static Phone update(PhoneDto dto, Phone ent) {
        Phone.PhoneBuilder builder = ent != null ? ent.toBuilder() : Phone.builder();
        if ( dto != null ) {
            if ( StringUtils.hasText(dto.getDialCode()) ) {
                builder = builder.dialCode(StringUtils.trimAllWhitespace(dto.getDialCode()));
            }
            if ( StringUtils.hasText(dto.getRawValue()) ) {
                builder = builder.rawValue(StringUtils.trimAllWhitespace(dto.getRawValue()));
            }
            if ( StringUtils.hasText(dto.getValue()) ) {
                builder = builder.value(StringUtils.trimAllWhitespace(dto.getValue()));
            }
        }
        return builder.build();
    }
}
