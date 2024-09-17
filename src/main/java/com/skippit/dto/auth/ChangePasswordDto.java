package com.skippit.dto.auth;

import com.skippit.validation.groups.settings.PasswordChangeValidationGroup;
import com.skippit.validation.groups.settings.PasswordForgotValidationGroup;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.NotNull;

/**
 * @author TnT
 */
@Data
public class ChangePasswordDto {

    private String token;

    @NotNull(
        message = "error.passwd.null",
        groups = { PasswordChangeValidationGroup.class }
    )
    private String passwordOld;

    @NotNull(
        message = "error.passwd.null",
        groups = { PasswordChangeValidationGroup.class, PasswordForgotValidationGroup.class }
    )
    @Length(
        min = 8, max = 256, message = "error.passwd.length",
        groups = { PasswordChangeValidationGroup.class, PasswordForgotValidationGroup.class }
    )
    private String passwordNew;

    @NotNull(
        message = "error.passwd.repeat.null",
        groups = { PasswordChangeValidationGroup.class, PasswordForgotValidationGroup.class }
    )
    @Length(
        min = 8, max = 256, message = "error.passwd.repeat.length",
        groups = { PasswordChangeValidationGroup.class, PasswordForgotValidationGroup.class }
    )
    private String passwordRepeat;
}
