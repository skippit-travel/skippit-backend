package com.skippit.location;

import com.skippit.common.BaseModelDto;
import com.skippit.common.Status;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class AreaGroupDto extends BaseModelDto {
    private Status status;
    private String code;
    private List<AreaDto> areas;
}
