package com.tnt.skipper.dto.business.profile;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tnt.skipper.validation.account.ProfileCreateBasicsValidation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotEmpty;
import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class PhoneDto implements Serializable {

	private String dialCode;
	private String rawValue;

	@NotEmpty(message = "validation.error.phone.value.null", groups = ProfileCreateBasicsValidation.class)
	private String value;
}
