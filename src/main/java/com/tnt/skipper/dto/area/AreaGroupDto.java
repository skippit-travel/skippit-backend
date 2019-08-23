package com.tnt.skipper.dto.area;

import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.model.base.Status;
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
