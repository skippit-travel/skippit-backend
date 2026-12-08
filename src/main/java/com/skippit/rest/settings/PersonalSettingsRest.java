package com.skippit.rest.settings;

import com.skippit.dto.SettingsDto;
import com.skippit.dto.auth.ChangePasswordDto;
import com.skippit.model.user.User;
import com.skippit.security.model.AuthUser;
import com.skippit.security.model.AuthenticationError;
import com.skippit.security.model.AuthenticationResponse;
import com.skippit.security.service.AuthenticationService;
import com.skippit.security.utils.CurrentUser;
import com.skippit.service.user.UserFacade;
import com.skippit.service.user.UserService;
import com.skippit.transform.TransformUser;
import com.skippit.validation.groups.settings.EmailValidationGroup;
import com.skippit.validation.groups.settings.NameValidationGroup;
import com.skippit.validation.groups.settings.PasswordChangeValidationGroup;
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
    public SettingsDto settings(@CurrentUser AuthUser authUser) {
        User user = userService.findById(authUser.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return TransformUser.toSettingsDto(user);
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
        userDb.getCredentials().setEmail(dto.getEmail().toLowerCase());
        userDb = userService.save(userDb);

        return authenticationService.nativeWebLogin(userDb, response);
    }

    @PutMapping("/password")
    public ResponseEntity<AuthenticationResponse> password(
            @CurrentUser AuthUser user,
            @RequestBody
            @Validated(value = { PasswordChangeValidationGroup.class })
            ChangePasswordDto dto,
            HttpServletResponse response
    ) {
        User userDb = userService.findById(user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (userDb.getCredentials().getPassword().equals(passwordEncoder.encode(dto.getPasswordOld()))) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(AuthenticationError.of("error.password.change.old.not.match"));
        }

        userDb.getCredentials().setPassword(passwordEncoder.encode(dto.getPasswordNew()));
        userDb.setPasswordLastChanged(LocalDate.now(ZoneId.of("UTC")));
        userDb = userService.save(userDb);

        return authenticationService.nativeWebLogin(userDb, response);
    }
}
