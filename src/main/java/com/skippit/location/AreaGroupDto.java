package com.skippit.location;

import com.skippit.common.BaseModelDto;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class AreaGroupDto extends BaseModelDto {
    private String code;
}
