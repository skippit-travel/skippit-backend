package com.tnt.skipper.dto.register;

import lombok.Data;

import javax.validation.constraints.AssertTrue;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 *
 * @author TnT
 *
 */
@Data
public class RegisterDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private String role;

    @Email(message = "validation.error.email.invalid")
    @NotEmpty(message = "validation.error.email.null")
    private String email;

    @NotEmpty(message = "validation.error.firstName.null")
    private String firstName;

    @NotEmpty(message = "validation.error.lastName.null")
    private String lastName;

    @NotEmpty(message = "validation.error.password.null")
    private String password;

    @NotEmpty(message = "validation.error.passwordRepeat.null")
    private String passwordRepeat;

    @NotNull(message = "validation.error.terms.null")
    @AssertTrue(message = "validation.error.terms.not-accepted")
    private Boolean acceptTerms;
}
