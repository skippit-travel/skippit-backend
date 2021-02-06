package com.tnt.skipper.dto.account.business;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tnt.skipper.validation.account.AccountBasicsValidation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class PhoneDto implements Serializable {

	private String dialCode;
	private String rawValue;

	@NotEmpty(message = "validation.error.phone.value.null", groups = {AccountBasicsValidation.class})
	private String value;
}
