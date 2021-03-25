package com.tnt.skipper.transform.email;

import com.tnt.skipper.dto.email.EmailTranslationDto;
import com.tnt.skipper.model.email.EmailTranslation;

import java.util.Locale;

/**
 * @author TnT
 */
public class TransformEmailTranslation {

	/**
	 * Private constructor to hide the public implicit one
	 */
	private TransformEmailTranslation() {}

	/**
	 *
	 * @param entity ArEmailDetails entity to be transformed
	 * @return The transformed EmailDetailsDto
	 */
	public static EmailTranslationDto toDto(EmailTranslation entity) {
		return EmailTranslationDto.builder()
				.subject(entity.getSubject())
				.body(entity.getBody())
				.build();
	}

	/**
	 *
	 * @param locale The locale of translation
	 * @param dto EmailDetailsDto entity to be transformed
	 * @return The transformed ArEmailDetails
	 */
	public static EmailTranslation fromDto(Locale locale, EmailTranslationDto dto) {
		EmailTranslation entity = new EmailTranslation();
		entity.setLocale(locale);
		entity.setSubject(dto.getSubject());
		entity.setBody(dto.getBody());
		return entity;
	}
}
