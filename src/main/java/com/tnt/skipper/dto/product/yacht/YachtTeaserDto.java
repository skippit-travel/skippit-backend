package com.tnt.skipper.dto.product.yacht;

import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.dto.file.ImageDto;
import com.tnt.skipper.dto.product.CharterBaseDto;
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
}
