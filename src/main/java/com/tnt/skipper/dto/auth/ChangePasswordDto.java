package com.tnt.skipper.dto.auth;

import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotNull;

/**
 *
 * @author ato
 *
 */
@Data
public class ChangePasswordDto {

    private String token;
    private String passwordOld;

    @NotNull(message = "error.passwd.length")
    @Length(min = 8, max = 256, message = "error.passwd.length")
    private String passwordNew;

    @NotNull(message = "error.passwd.repeat.length")
    @Length(min = 8, max = 256, message = "error.passwd.repeat.length")
    private String passwordRepeat;
}
