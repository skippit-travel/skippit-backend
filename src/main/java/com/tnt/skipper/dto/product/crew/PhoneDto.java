package com.tnt.skipper.dto.product.crew;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tnt.skipper.validation.product.crew.CrewCreatePersonalValidation;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class PhoneDto implements Serializable {

	private String dialCode;
	private String rawValue;

	@NotEmpty(message = "validation.error.phone.value.null", groups = CrewCreatePersonalValidation.class)
	private String value;
}
