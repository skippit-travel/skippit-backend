package com.skippit.security.rest;

import com.skippit.email.EmailFacade;
import com.skippit.email.Recipient;
import com.skippit.push.PushDeviceService;
import com.skippit.security.model.RateLimit;
import com.skippit.security.service.RateLimiter;
import com.skippit.user.ChangePasswordDto;
import com.skippit.user.PasswordForgotValidationGroup;
import com.skippit.user.RefreshTokenService;
import com.skippit.user.User;
import com.skippit.user.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.ZonedDateTime;
import java.util.UUID;

@RestController
@RequestMapping(value = "/authentication/forgot")
public class ForgotPasswordRest {
    private static final Duration RESET_TOKEN_LIFETIME = Duration.ofHours(1);

    private final EmailFacade emailFacade;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;
    private final PushDeviceService pushDeviceService;
    private final RateLimiter rateLimiter;

    public ForgotPasswordRest(
            EmailFacade emailFacade,
            UserService userService,
            PasswordEncoder passwordEncoder,
            RefreshTokenService refreshTokenService,
            PushDeviceService pushDeviceService,
            RateLimiter rateLimiter
    ) {
        this.emailFacade = emailFacade;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.refreshTokenService = refreshTokenService;
        this.pushDeviceService = pushDeviceService;
        this.rateLimiter = rateLimiter;
    }

    @PostMapping
    public void forgotPassword(@RequestBody String email, HttpServletRequest request) {
        rateLimiter.checkAddress(RateLimit.PASSWORD_RESETS_PER_ADDRESS, request);
        userService.findByEmail(email).ifPresent(u -> {
            // Over the limit answers 200 without an email: a 429 would reveal that the email has an account.
            if (!rateLimiter.tryAcquire(RateLimit.PASSWORD_RESET_EMAILS_PER_USER, u.getId().toString())) {
                return;
            }
            u.setForgotPasswordToken(UUID.randomUUID().toString());
            u.setForgotPasswordTokenExpiresAt(ZonedDateTime.now().plus(RESET_TOKEN_LIFETIME));
            userService.save(u);
            emailFacade.sendForgotPassword(
                    Recipient.of(u.getCredentials().getEmail(), u.getLocale()),
                    u.getUserDetails().getFirstName(),
                    u.getForgotPasswordToken()
            );
        });
    }

    @PutMapping
    public void forgotPasswordChange(
            @RequestBody
            @Validated(value = { PasswordForgotValidationGroup.class })
            ChangePasswordDto dto
    ) {
        if ( StringUtils.isEmpty(dto.getToken()) ) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        User user = userService.findByForgotPasswordToken(dto.getToken())
                .filter(u -> u.getForgotPasswordTokenExpiresAt() != null && ZonedDateTime.now().isBefore(u.getForgotPasswordTokenExpiresAt()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        if ( !dto.getPasswordNew().equals(dto.getPasswordRepeat()) ) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        user.setForgotPasswordToken(null);
        user.setForgotPasswordTokenExpiresAt(null);
        user.getCredentials().setPassword(passwordEncoder.encode(dto.getPasswordNew()));
        userService.save(user);
        refreshTokenService.deleteByUserId(user.getId());
        pushDeviceService.removeAllOf(user.getId());
        rateLimiter.reset(RateLimit.FAILED_LOGINS_PER_EMAIL, user.getCredentials().getEmail());
        emailFacade.sendPasswordChanged(
                Recipient.of(user.getCredentials().getEmail(), user.getLocale()),
                user.getUserDetails().getFirstName()
        );
    }
}
