package com.skippit.dto.commons;

import com.skippit.dto.base.BaseModelDto;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
public class BaseDto extends BaseModelDto {
    private Float latitude;
    private Float longitude;
    private String location;
}
