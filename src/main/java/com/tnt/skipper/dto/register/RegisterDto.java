package com.tnt.skipper.dto.register;

import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.AssertTrue;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

/**
 * @author TnT
 */
@Data
public class RegisterDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<String> roles;

    @Email(message = "validation.error.email.invalid")
    @NotEmpty(message = "validation.error.email.null")
    private String email;

    @NotEmpty(message = "validation.error.firstName.null")
    private String firstName;

    @NotEmpty(message = "validation.error.lastName.null")
    private String lastName;

    @NotEmpty(message = "validation.error.password.null")
    @Length(min = 8, max = 256, message = "error.passwd.repeat.length")
    private String password;

    @NotEmpty(message = "validation.error.passwordRepeat.null")
    @Length(min = 8, max = 256, message = "error.passwd.repeat.length")
    private String passwordRepeat;

    @AssertTrue(message = "validation.error.terms.not-accepted")
    private boolean acceptTerms = false;
}
