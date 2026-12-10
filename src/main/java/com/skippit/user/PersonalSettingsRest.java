package com.skippit.user;

import com.skippit.security.model.AuthUser;
import com.skippit.security.model.AuthenticationError;
import com.skippit.security.model.AuthenticationResponse;
import com.skippit.security.service.AuthenticationService;
import com.skippit.security.utils.CurrentUser;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;

@RestController
@RequestMapping(value = "/api/settings/personal")
public class PersonalSettingsRest {
    private final UserFacade userFacade;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationService authenticationService;
    private final RefreshTokenService refreshTokenService;

    public PersonalSettingsRest(
            UserFacade userFacade,
            UserService userService,
            PasswordEncoder passwordEncoder,
            AuthenticationService authenticationService,
            RefreshTokenService refreshTokenService
    ) {
        super();
        this.userFacade = userFacade;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.authenticationService = authenticationService;
        this.refreshTokenService = refreshTokenService;
    }

    @GetMapping
    public SettingsResponse settings(@CurrentUser AuthUser authUser) {
        return userService.findSettings(authUser.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PutMapping("/name")
    public ResponseEntity<AuthenticationResponse> name(
            @CurrentUser AuthUser user,
            @RequestBody @Validated(NameValidationGroup.class) SettingsDto dto,
            HttpServletResponse response
    ) {
        userFacade.updateName(user.getId(), dto.getFirstName(), dto.getLastName());
        return authenticationService.generateJWTResponse(response, user, Arrays.asList("token", "idtoken"));
    }

    @PutMapping("/email")
    public ResponseEntity<AuthenticationResponse> email(
            @CurrentUser AuthUser user,
            @RequestBody @Validated(EmailValidationGroup.class) SettingsDto dto,
            HttpServletResponse response
    ) {
        boolean hasConflict = userService.findByEmail(dto.getEmail())
                .filter(userExists -> !userExists.getId().equals(user.getId()))
                .isPresent();

        if ( hasConflict ) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }

        User userDb = userService.findById(user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        String newEmail = dto.getEmail().toLowerCase();
        if (!newEmail.equals(userDb.getCredentials().getEmail())) {
            // a pending confirmation link went to the old address and must not confirm the new one
            userDb.setConfirmationToken(null);
        }
        userDb.getCredentials().setEmail(newEmail);
        userDb = userService.save(userDb);

        return authenticationService.nativeWebLogin(userDb.getId(), response);
    }

    @PutMapping("/password")
    public ResponseEntity<AuthenticationResponse> password(
            @CurrentUser AuthUser user,
            @RequestBody
            @Validated(value = { PasswordChangeValidationGroup.class })
            ChangePasswordDto dto,
            HttpServletResponse response
    ) {
        if (!dto.getPasswordNew().equals(dto.getPasswordRepeat())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        User userDb = userService.findById(user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        String storedPassword = userDb.getCredentials().getPassword();
        boolean oldPasswordMatches = !AuthUtils.SOCIAL_PASSWORD_SSO.equals(storedPassword)
                && passwordEncoder.matches(dto.getPasswordOld(), storedPassword);
        if (!oldPasswordMatches) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(AuthenticationError.of("error.password.change.old.not.match"));
        }

        userDb.getCredentials().setPassword(passwordEncoder.encode(dto.getPasswordNew()));
        userDb.setPasswordLastChanged(LocalDate.now(ZoneId.of("UTC")));
        userDb = userService.save(userDb);
        refreshTokenService.deleteByUserId(userDb.getId());

        return authenticationService.nativeWebLogin(userDb.getId(), response);
    }
}
