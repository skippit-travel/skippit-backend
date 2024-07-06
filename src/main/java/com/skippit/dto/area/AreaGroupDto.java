package com.skippit.dto.area;

import com.skippit.dto.base.BaseModelDto;
import com.skippit.model.base.Status;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AreaGroupDto extends BaseModelDto {
	private Status status;
	private String code;
	private List<AreaDto> areas;
}
