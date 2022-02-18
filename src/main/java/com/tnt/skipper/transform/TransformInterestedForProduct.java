package com.tnt.skipper.transform;

import com.tnt.skipper.dto.interested.InterestedForProductDto;
import com.tnt.skipper.model.newsletter.Newsletter;

import java.util.UUID;

/**
 * @author TnT
 */
public class TransformInterestedForProduct {

	/**
	 * Private constructor to hide the public implicit one
	 */
	private TransformInterestedForProduct() {}

	public static Newsletter fromDto(InterestedForProductDto dto) {
		Newsletter entity = new Newsletter();
		entity.setEmail(dto.getEmail());
		entity.setAccountTypes(dto.getAccountTypes());
		entity.setUnsubscribeToken(UUID.randomUUID().toString());
		return entity;
	}
}
