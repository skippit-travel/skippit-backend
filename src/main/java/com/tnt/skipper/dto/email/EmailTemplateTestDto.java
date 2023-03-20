package com.tnt.skipper.dto.email;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.node.ArrayNode;
import lombok.Data;

import jakarta.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.Locale;

/**
 * @author TnT
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EmailTemplateTestDto implements Serializable {
	@NotEmpty(message = "email.template.test.email.null")
	private String email;
	private Locale locale;
	private ArrayNode params;
}
