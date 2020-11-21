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
	 * Private constructor to hide the public implicit one
	 */
	private TransformBase() {}

	/**
	 *
	 * @param ent Entity to be transformed
	 * @param dto Dto where to copy
	 * @param <T> Entity generic
	 * @param <D> Dto generic
	 * @return The transformed entity
	 */
	public static <T extends BaseModel, D extends BaseModelDto> T fromDto(T ent, D dto) {
		ent.setId(dto.getId());
		return ent;
	}

	/**
	 *
	 * @param dto Dto to be transformed
	 * @param ent Entity where to copy
	 * @param <T> Entity generic
	 * @param <D> Dto generic
	 * @return The transformed dto
	 */
	public static <T extends BaseModel, D extends BaseModelDto> D toDto(D dto, T ent) {
		dto.setId(ent.getId());
		return dto;
	}
}
