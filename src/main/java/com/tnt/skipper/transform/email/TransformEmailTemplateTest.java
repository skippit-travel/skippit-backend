package com.tnt.skipper.transform.email;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.tnt.skipper.dto.email.EmailTemplateTestDto;
import com.tnt.skipper.model.email.EmailTemplateTest;

/**
 * @author TnT
 */
public class TransformEmailTemplateTest {

	/**
	 * Private constructor to hide the public implicit one
	 */
	private TransformEmailTemplateTest() {}

	/**
	 *
	 * @param entity ArEmailTemplateTest entity to be transformed
	 * @return The transformed EmailTemplateTestDto
	 */
	public static EmailTemplateTestDto toDto(EmailTemplateTest entity) {
		if ( entity == null ) return null;
		try {
			ObjectMapper mapper = new ObjectMapper();

			EmailTemplateTestDto dto = new EmailTemplateTestDto();
			dto.setEmail(entity.getEmail());
			dto.setParams(mapper.readValue(entity.getParams(), ArrayNode.class));

			return dto;
		}
		catch (JsonProcessingException e) {
			e.printStackTrace();
			return null;
		}
	}

	/**
	 *
	 * @param dto EmailTemplateTestDto entity to be transformed
	 * @return The transformed ArEmailTemplateTest
	 */
	public static EmailTemplateTest fromDto(EmailTemplateTestDto dto) {
		if ( dto == null ) return null;
		try {
			ObjectMapper mapper = new ObjectMapper();

			EmailTemplateTest test = new EmailTemplateTest();
			test.setEmail(dto.getEmail());
			test.setLocale(dto.getLocale());
			test.setParams(mapper.writeValueAsString(dto.getParams()));

			return test;
		}
		catch (JsonProcessingException e) {
			e.printStackTrace();
			return null;
		}
	}
}
