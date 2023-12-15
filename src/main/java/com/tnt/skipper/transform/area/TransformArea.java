package com.tnt.skipper.transform.area;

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

    public static Area fromDto(AreaDto dto) {
        return fromDto(dto, false);
    }

    public static Area fromDto(AreaDto dto, boolean ignoreAreaGroup) {
        return Area.builder()
                .id(dto.getId())
                .status(dto.getStatus())
                .code(dto.getCode())
                .order(dto.getOrder())
                .isPort(dto.getIsPort())
                .keywords(dto.getKeywords())
                .areaGroup(!ignoreAreaGroup ? TransformAreaGroup.fromDto(dto.getAreaGroup(), true): null)
                .build();
    }

	public static Area fromDtoAdmin(AreaDto dto) {
		Area ent = new Area();
		ent.setId(dto.getId());
		ent.setStatus(dto.getStatus());
		ent.setCode(dto.getCode());
		ent.setOrder(dto.getOrder());
		ent.setIsPort(dto.getIsPort());
		ent.setKeywords(dto.getKeywords());
		ent.setAreaGroup(TransformAreaGroup.fromDtoAdmin(dto.getAreaGroup()));
		return ent;
	}

	public static AreaDto toDtoAdmin(Area ent) {
		return AreaDto.builder()
			.id(ent.getId())
			.status(ent.getStatus())
			.code(ent.getCode())
			.order(ent.getOrder())
			.isPort(ent.getIsPort())
			.keywords(ent.getKeywords())
			.areaGroup(TransformAreaGroup.toDtoAdmin(ent.getAreaGroup()))
			.build();
	}

	public static AreaDto toDtoPublic(Area ent) {
		return AreaDto.builder()
			.id(ent.getId())
			.code(ent.getCode())
			.order(ent.getOrder())
			.isPort(ent.getIsPort())
			.keywords(ent.getKeywords())
			.areaGroup(TransformAreaGroup.toDtoAdmin(ent.getAreaGroup()))
			.build();
	}
}
