package com.tnt.skipper.dto.register;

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

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPasswordRepeat() {
        return passwordRepeat;
    }

    public void setPasswordRepeat(String passwordRepeat) {
        this.passwordRepeat = passwordRepeat;
    }

    public Boolean getAcceptTerms() {
        return acceptTerms;
    }

    public void setAcceptTerms(Boolean acceptTerms) {
        this.acceptTerms = acceptTerms;
    }
}
