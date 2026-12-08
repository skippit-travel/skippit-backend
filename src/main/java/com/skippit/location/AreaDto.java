package com.skippit.location;

import com.skippit.common.BaseModelDto;
import com.skippit.common.Status;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class AreaDto extends BaseModelDto {
    private Status status;
    private String code;
    private String keywords;
    private Boolean isPort;
    private Integer order;
    private AreaGroupDto areaGroup;
}
