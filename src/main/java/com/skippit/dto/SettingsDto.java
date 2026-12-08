package com.skippit.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.validation.groups.settings.EmailValidationGroup;
import com.skippit.validation.groups.settings.NameValidationGroup;
import com.skippit.validation.groups.settings.PasswordChangeValidationGroup;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import java.time.LocalDate;

@Data
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class SettingsDto {
    @NotEmpty(message = "error.email.empty", groups = EmailValidationGroup.class)
    @Email(groups = EmailValidationGroup.class)
    private String email;

    @Size(min = 2, message = "min", groups = NameValidationGroup.class)
    @NotEmpty(message = "null", groups = NameValidationGroup.class)
    private String firstName;

    @Size(min = 2, message = "min", groups = NameValidationGroup.class)
    @NotEmpty(message = "null", groups = NameValidationGroup.class)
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
