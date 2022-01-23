package com.tnt.skipper.transform;

import com.tnt.skipper.dto.interested.InterestedForProductDto;
import com.tnt.skipper.model.interested.InterestedForProduct;

/**
 * @author TnT
 */
public class TransformInterestedForProduct {

	/**
	 * Private constructor to hide the public implicit one
	 */
	private TransformInterestedForProduct() {}

	public static InterestedForProduct fromDto(InterestedForProductDto dto) {
		InterestedForProduct entity = new InterestedForProduct();
		entity.setEmail(dto.getEmail());
		entity.setAccountTypes(dto.getAccountTypes());
		return entity;
	}
}
