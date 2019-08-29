package com.tnt.skipper.transform;

import com.tnt.skipper.dto.area.AreaGroupDto;
import com.tnt.skipper.model.area.AreaGroup;

/**
 *
 * @author TnT
 *
 */
public class TransformAreaGroup {

	/**
	 *
	 * @param ent
	 * @return
	 */
	public static AreaGroupDto toDto(AreaGroup ent) {
		AreaGroupDto dto = new AreaGroupDto();
		dto.setId(ent.getId());
		dto.setCode(ent.getCode());
		return dto;
	}

	/**
	 *
	 * @param dto
	 * @return
	 */
	public static AreaGroup fromDtoAdmin(AreaGroupDto dto) {
		AreaGroup ent = new AreaGroup();
		ent.setId(dto.getId());
		ent.setStatus(dto.getStatus());
		ent.setCode(dto.getCode());
		return ent;
	}

	/**
	 *
	 * @param ent
	 * @return
	 */
	public static AreaGroupDto toDtoAdmin(AreaGroup ent) {
		if ( ent == null ) return null;
		AreaGroupDto dto = new AreaGroupDto();
		dto.setId(ent.getId());
		dto.setStatus(ent.getStatus());
		dto.setCode(ent.getCode());
		// Do not try to transform areas here,
		// because it'll create a cycle and stack overflow as a result
		return dto;
	}
}
