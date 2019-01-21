package com.tnt.skipper.dto.account.business;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tnt.skipper.model.account.business.BusinessAccountType;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Data
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class BusinessAccountDto implements Serializable {
	private static final long serialVersionUID = 1L;

	private Long id;

	@NotEmpty(message = "validation.error.types.null")
	private List<BusinessAccountType> types;

	@NotEmpty(message = "validation.error.firstName.null")
	private String firstName;

	@NotEmpty(message = "validation.error.lastName.null")
	private String lastName;

	@NotEmpty(message = "validation.error.bio.null")
	private String bio;

	@NotEmpty(message = "validation.error.phone.null")
	private String phone;

	@NotNull(message = "validation.error.birthday.null")
	private LocalDate birthday;

	@NotEmpty(message = "validation.error.licences.null")
	private List<Long> licences;

	@NotEmpty(message = "validation.error.languages.null")
	private List<Long> languages;

	@NotEmpty(message = "validation.error.workingAreas.null")
	private List<Long> workingAreas;

	@NotEmpty(message = "validation.error.characters.null")
	private List<Long> characters;
}
