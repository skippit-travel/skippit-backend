package com.tnt.skipper.transform;

import com.tnt.skipper.dto.area.AreaGroupDto;
import com.tnt.skipper.model.area.AreaGroup;
import com.tnt.skipper.utils.ListUtils;

import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
public class TransformAreaGroup {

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
		if ( !ListUtils.isEmpty(dto.getAreas()) ) {
			ent.setAreas(
				dto.getAreas()
					.stream()
					.map(TransformArea::fromDtoAdmin)
					.collect(Collectors.toSet())
			);
		}
		return ent;
	}

	/**
	 *
	 * @param ent
	 * @return
	 */
	public static AreaGroupDto toDtoAdmin(AreaGroup ent) {
		AreaGroupDto dto = new AreaGroupDto();
		dto.setId(ent.getId());
		dto.setStatus(ent.getStatus());
		dto.setCode(ent.getCode());
		if ( !ListUtils.isEmpty(ent.getAreas()) ) {
			dto.setAreas(ent.getAreas().stream().map(TransformArea::toDtoAdmin).collect(Collectors.toList()));
		}
		return dto;
	}
}
