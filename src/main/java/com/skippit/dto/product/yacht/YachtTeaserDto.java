package com.skippit.dto.product.yacht;

import com.skippit.dto.base.BaseModelDto;
import com.skippit.dto.booking.OfferDto;
import com.skippit.dto.file.ImageDto;
import com.skippit.dto.product.CharterBaseDto;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
public class YachtTeaserDto extends BaseModelDto {
    private String name;
    private ImageDto image;
    private CharterBaseDto base;
    private OfferDto offer;
}
