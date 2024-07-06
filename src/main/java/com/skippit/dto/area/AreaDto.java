package com.skippit.dto.area;

import com.skippit.dto.base.BaseModelDto;
import com.skippit.model.base.Status;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * @author TnT
 */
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
