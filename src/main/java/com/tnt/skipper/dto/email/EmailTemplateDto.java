package com.tnt.skipper.dto.email;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.model.email.EmailEvent;
import com.tnt.skipper.validation.email.HasDefaultLocale;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.Locale;
import java.util.Map;

/**
 * @author TnT
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EmailTemplateDto extends BaseModelDto {

	@NotNull(message = "email.template.event.null")
	private EmailEvent event;

	@Valid
	private EmailTemplateTestDto test;

	@Valid
	@HasDefaultLocale
	private Map<Locale, EmailTranslationDto> translations;
}
