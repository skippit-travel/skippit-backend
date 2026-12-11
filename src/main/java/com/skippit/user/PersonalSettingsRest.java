package com.skippit.user;

import com.skippit.security.model.AuthUser;
import com.skippit.security.model.AuthenticationError;
import com.skippit.security.model.AuthenticationResponse;
import com.skippit.security.service.AuthenticationService;
import com.skippit.security.utils.CurrentUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.Locale;

@RestController
@RequestMapping(value = "/api/settings/personal")
public class PersonalSettingsRest {
    private final UserFacade userFacade;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationService authenticationService;

    public PersonalSettingsRest(
            UserFacade userFacade,
            UserService userService,
            PasswordEncoder passwordEncoder,
            AuthenticationService authenticationService
    ) {
        super();
        this.userFacade = userFacade;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.authenticationService = authenticationService;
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
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        userFacade.updateName(user.getId(), dto.getFirstName(), dto.getLastName());
        return authenticationService.generateJWTResponse(request, response, user, Arrays.asList("token", "idtoken"));
    }

    @PutMapping("/locale")
    public void locale(@CurrentUser AuthUser user, @RequestBody @Valid LocaleDto dto) {
        userService.updateLocale(user.getId(), Locale.of(dto.locale()));
    }

    @PutMapping("/email")
    public ResponseEntity<AuthenticationResponse> email(
            @CurrentUser AuthUser user,
            @RequestBody @Validated(EmailValidationGroup.class) SettingsDto dto,
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        User userDb = userService.findById(user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Credentials credentials = userDb.getCredentials();
        if (credentials.hasPassword() && !passwordMatches(dto.getPassword(), credentials)) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(AuthenticationError.of("error.email.change.password.not.match"));
        }

        boolean hasConflict = userService.findByEmail(dto.getEmail())
                .filter(userExists -> !userExists.getId().equals(user.getId()))
                .isPresent();

        if ( hasConflict ) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }

        String newEmail = dto.getEmail().toLowerCase();
        if (!newEmail.equals(credentials.getEmail())) {
            // a pending confirmation link went to the old address and must not confirm the new one
            userDb.setConfirmationToken(null);
        }
        credentials.setEmail(newEmail);
        userDb = userService.save(userDb);

        return authenticationService.nativeWebLogin(userDb.getId(), request, response);
    }

    @PutMapping("/password")
    public ResponseEntity<AuthenticationResponse> password(
            @CurrentUser AuthUser user,
            @RequestBody
            @Validated(value = { PasswordChangeValidationGroup.class })
            ChangePasswordDto dto,
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        if (!dto.getPasswordNew().equals(dto.getPasswordRepeat())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        User userDb = userService.findById(user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!passwordMatches(dto.getPasswordOld(), userDb.getCredentials())) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(AuthenticationError.of("error.password.change.old.not.match"));
        }

        userFacade.changePassword(userDb, dto.getPasswordNew());

        return authenticationService.nativeWebLogin(userDb.getId(), request, response);
    }

    private boolean passwordMatches(String password, Credentials credentials) {
        return password != null
                && credentials.hasPassword()
                && passwordEncoder.matches(password, credentials.getPassword());
    }
}
