package com.tnt.skipper.transform;

import com.tnt.skipper.dto.area.AreaDto;
import com.tnt.skipper.model.area.Area;
import com.tnt.skipper.model.area.AreaGroup;
import com.tnt.skipper.model.base.Status;

/**
 * @author TnT
 */
public class TransformArea {

	/**
	 * Private constructor to hide the public implicit one
	 */
	private TransformArea() {}

	public static Area get(Long id, String code, AreaGroup areaGroup) {
		var area = new Area();
		area.setStatus(Status.ACTIVE);
		area.setId(id);
		area.setCode(code);
		area.setIsPort(Boolean.FALSE);
		area.setAreaGroup(areaGroup);
		return area;
	}

	public static Area fromDtoAdmin(AreaDto dto) {
		Area ent = new Area();
		ent.setId(dto.getId());
		ent.setStatus(dto.getStatus());
		ent.setCode(dto.getCode());
		ent.setIsPort(dto.getIsPort());
		ent.setKeywords(dto.getKeywords());
		ent.setAreaGroup(TransformAreaGroup.fromDtoAdmin(dto.getAreaGroup()));
		return ent;
	}

	public static AreaDto toDtoAdmin(Area ent) {
		AreaDto dto = new AreaDto();
		dto.setId(ent.getId());
		dto.setStatus(ent.getStatus());
		dto.setCode(ent.getCode());
		dto.setIsPort(ent.getIsPort());
		dto.setKeywords(ent.getKeywords());
		dto.setAreaGroup(TransformAreaGroup.toDtoAdmin(ent.getAreaGroup()));
		return dto;
	}

	public static AreaDto toDtoPublic(Area ent) {
		AreaDto dto = new AreaDto();
		dto.setId(ent.getId());
		dto.setCode(ent.getCode());
		dto.setIsPort(ent.getIsPort());
		dto.setKeywords(ent.getKeywords());
		dto.setAreaGroup(TransformAreaGroup.toDtoPublic(ent.getAreaGroup()));
		return dto;
	}
}
