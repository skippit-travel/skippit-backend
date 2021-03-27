package com.tnt.skipper.dto;

import com.tnt.skipper.dto.base.BaseModelDto;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author TnT
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class RoleDto extends BaseModelDto {
    private String code;
    private String description;
}