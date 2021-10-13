package com.tnt.skipper.transform.email;

import com.tnt.skipper.dto.email.EmailTemplateDto;
import com.tnt.skipper.dto.email.EmailTranslationDto;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.email.EmailEvent;
import com.tnt.skipper.model.email.EmailTemplate;
import com.tnt.skipper.model.email.EmailTranslation;

import java.util.*;

/**
 * @author TnT
 */
public class TransformEmailTemplate {

	/**
	 * Private constructor to hide the public implicit one
	 */
	private TransformEmailTemplate() {}

	public static EmailTemplate get(Long id, EmailEvent event, Set<EmailTranslation> translations) {
		var template = new EmailTemplate();
		template.setId(id);
		template.setStatus(Status.ACTIVE);
		template.setEvent(event);
		template.setTranslations(translations);
		return template;
	}

	/**
	 *
	 * @param entity ArEmailTemplate entity to be transformed
	 * @return The transformed EmailTemplateDto
	 */
	public static EmailTemplateDto toDto(EmailTemplate entity) {

		Map<Locale, EmailTranslationDto> translations = new HashMap<>();
		entity.getTranslations()
			.forEach(translation -> translations.put(translation.getLocale(), TransformEmailTranslation.toDto(translation)));

		return EmailTemplateDto.builder()
				.id(entity.getId())
				.status(entity.getStatus())
				.event(entity.getEvent())
				.translations(translations)
				.test(TransformEmailTemplateTest.toDto(entity.getTest()))
				.build();
	}

	/**
	 *
	 * @param dto EmailTemplateTestDto entity to be transformed
	 * @return The transformed ArEmailTemplate
	 */
	public static EmailTemplate fromDto(EmailTemplateDto dto) {

		Set<EmailTranslation> translations = new HashSet<>();
		dto.getTranslations()
				.forEach((locale, translation) -> translations.add(TransformEmailTranslation.fromDto(locale, translation)));

		EmailTemplate entity = new EmailTemplate();
		entity.setId(dto.getId());
		entity.setStatus(dto.getStatus());
		entity.setEvent(dto.getEvent());
		entity.setTranslations(translations);
		entity.setTest(TransformEmailTemplateTest.fromDto(dto.getTest()));

		return entity;
	}
}
