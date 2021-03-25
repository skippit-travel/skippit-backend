package com.tnt.skipper.dto.email;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Locale;

/**
 * @author TnT
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailTranslationDto implements Serializable {

//	@NotNull(message = "email.translation.locale.null")
//	private Locale locale;

	@NotEmpty(message = "email.translation.subject.null")
	private String subject;

	@NotEmpty(message = "email.translation.body.null")
	private String body;
}
