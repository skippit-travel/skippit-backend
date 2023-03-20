package com.tnt.skipper.dto;

import com.tnt.skipper.validation.settings.PasswordChangeValidationGroup;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * @author TnT
 */
@Data
public class SettingsDto {
	private String email;
	private String firstName;
	private String lastName;

	@NotNull(message = "error.passwd.length", groups = { PasswordChangeValidationGroup.class })
	private String passwordOld;

	@NotNull(message = "error.passwd.length", groups = { PasswordChangeValidationGroup.class })
	@Length(min = 8, max = 256, message = "error.passwd.length", groups = { PasswordChangeValidationGroup.class })
	private String passwordNew;

	@NotNull(message = "error.passwd.repeat.length", groups = { PasswordChangeValidationGroup.class })
	@Length(min = 8, max = 256, message = "error.passwd.repeat.length", groups = { PasswordChangeValidationGroup.class })
	private String passwordRepeat;

	private LocalDate passwordLastChanged;
}
