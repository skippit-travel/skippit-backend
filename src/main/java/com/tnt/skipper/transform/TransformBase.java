package com.tnt.skipper.transform;

import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.model.base.BaseModel;

/**
 *
 * @author TnT
 *
 */
public class TransformBase {

	/**
	 *
	 * @param ent
	 * @param dto
	 * @param <T>
	 * @param <R>
	 * @return
	 */
	public static <T extends BaseModel, R extends BaseModelDto> T fromDto(T ent, R dto) {
		ent.setId(dto.getId());
		return ent;
	}

	/**
	 *
	 * @param dto
	 * @param ent
	 * @param <T>
	 * @param <R>
	 * @return
	 */
	public static <T extends BaseModel, R extends BaseModelDto> R toDto(R dto, T ent) {
		dto.setId(ent.getId());
		return dto;
	}
}
