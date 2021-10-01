package com.tnt.skipper.dto.area;

import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.model.base.Status;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author TnT
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AreaDto extends BaseModelDto {
	private Status status;
	private String code;
	private String keywords;
	private Boolean isPort;
	private AreaGroupDto areaGroup;
}
