package com.tnt.skipper.dto.auth;

import com.tnt.skipper.validation.settings.PasswordChangeValidationGroup;
import com.tnt.skipper.validation.settings.PasswordForgotValidationGroup;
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
