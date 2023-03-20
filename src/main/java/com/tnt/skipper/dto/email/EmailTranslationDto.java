package com.tnt.skipper.dto.email;

import com.tnt.skipper.model.base.Status;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotEmpty;
import java.io.Serializable;

/**
 * @author TnT
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailTranslationDto implements Serializable {

	private Long id;
	private Status status;

	@NotEmpty(message = "email.translation.subject.null")
	private String subject;

	@NotEmpty(message = "email.translation.body.null")
	private String body;
}
