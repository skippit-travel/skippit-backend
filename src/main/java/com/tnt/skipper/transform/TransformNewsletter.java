package com.tnt.skipper.transform;

import com.tnt.skipper.dto.newsletter.LaunchNewsletterDto;
import com.tnt.skipper.dto.newsletter.NewsletterDto;
import com.tnt.skipper.model.newsletter.Newsletter;

import java.util.UUID;

/**
 * @author TnT
 */
public class TransformNewsletter {

	/**
	 * Private constructor to hide the public implicit one
	 */
	private TransformNewsletter() {}

	public static NewsletterDto toDtoAdmin(Newsletter entity) {
		return NewsletterDto.builder()
				.id(entity.getId())
				.insertedAt(entity.getInsertedAt())
				.type(entity.getType())
				.email(entity.getEmail())
				.unsubscribeToken(entity.getUnsubscribeToken())
				.accountTypes(entity.getAccountTypes())
				.build();
	}

	public static Newsletter fromDto(LaunchNewsletterDto dto) {
		Newsletter entity = new Newsletter();
		entity.setEmail(dto.getEmail());
		entity.setAccountTypes(dto.getAccountTypes());
		entity.setUnsubscribeToken(UUID.randomUUID().toString());
		return entity;
	}
}
