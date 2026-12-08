package com.skippit.security.rest;

import com.skippit.dto.auth.ChangePasswordDto;
import com.skippit.model.user.User;
import com.skippit.service.email.EmailFacade;
import com.skippit.service.user.RefreshTokenService;
import com.skippit.service.user.UserService;
import com.skippit.validation.groups.settings.PasswordForgotValidationGroup;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.ZonedDateTime;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping(value = "/authentication/forgot")
public class ForgotPasswordRest {
    private static final Duration RESET_TOKEN_LIFETIME = Duration.ofHours(1);

    private final EmailFacade emailFacade;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;

    public ForgotPasswordRest(
            EmailFacade emailFacade,
            UserService userService,
            PasswordEncoder passwordEncoder,
            RefreshTokenService refreshTokenService
    ) {
        this.emailFacade = emailFacade;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.refreshTokenService = refreshTokenService;
    }

    @PostMapping
    public ResponseEntity<Object> forgotPassword(@RequestBody String email) {
        userService.findByEmail(email).ifPresent(u -> {
            u.setForgotPasswordToken(UUID.randomUUID().toString());
            u.setForgotPasswordTokenExpiresAt(ZonedDateTime.now().plus(RESET_TOKEN_LIFETIME));
            userService.save(u);
            emailFacade.sendForgotPassword(
                    u.getCredentials().getEmail(),
                    u.getUserDetails().getFirstName(),
                    u.getForgotPasswordToken()
            );
        });

        return ResponseEntity.ok("");
    }

    @PutMapping
    public ResponseEntity<Object> forgotPasswordChange(
            @RequestBody
            @Validated(value = { PasswordForgotValidationGroup.class })
            ChangePasswordDto dto
    ) {
        if ( StringUtils.isEmpty(dto.getToken()) ) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("error.forgot.change.token.null");
        }

        Optional<User> user = userService.findByForgotPasswordToken(dto.getToken())
                .filter(u -> u.getForgotPasswordTokenExpiresAt() != null && ZonedDateTime.now().isBefore(u.getForgotPasswordTokenExpiresAt()));
        if ( user.isEmpty() ) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("");
        }

        if ( !dto.getPasswordNew().equals(dto.getPasswordRepeat()) ) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("error.forgot.change.passwords.not.match");
        }

        user.ifPresent(u -> {
            u.setForgotPasswordToken(null);
            u.setForgotPasswordTokenExpiresAt(null);
            u.getCredentials().setPassword(passwordEncoder.encode(dto.getPasswordNew()));
            u = userService.save(u);
            refreshTokenService.deleteByUserId(u.getId());
            emailFacade.sendPasswordChanged(
                    u.getCredentials().getEmail(),
                    u.getUserDetails().getFirstName()
            );
        });

        return ResponseEntity.ok("");
    }
}
