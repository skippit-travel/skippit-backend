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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/settings/personal")
public class PersonalSettingsRest {

    private final UserFacade userFacade;
	private final UserService userService;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationService authenticationService;

	/**
	 * Constructor
	 *
     * @param userFacade UserFacade
	 * @param userService UserService
	 * @param passwordEncoder PasswordEncoder
	 * @param authenticationService LoginService
	 */
	@Autowired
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

	/**
	 *
	 * @param authUser Logged in user
	 * @return The response
	 */
	@GetMapping
	public ResponseEntity<SettingsDto> settings(@CurrentUser AuthUser authUser) {
		User user = userService.findOne(authUser.getId());
		return ResponseEntity.ok(TransformUser.toSettingsDto(user));
	}

	/**
	 * Update user name
	 *
	 * @param user Logged in user
	 * @param dto SettingsDto containing id and name
	 * @param response The http response where to set the refresh token cookie
	 * @return The response
	 */
	@PutMapping("/name")
	public ResponseEntity<AuthenticationResponse> name(
            @CurrentUser AuthUser user,
            @RequestBody @Validated(NameValidationGroup.class) SettingsDto dto,
            HttpServletResponse response
    ) {
        userFacade.updateName(user.getId(), dto.getFirstName(), dto.getLastName());
        return authenticationService.generateJWTResponse(response, user, Arrays.asList("token", "idtoken"));
	}

	/**
	 * Update user email
	 *
	 * @param user Logged in user
	 * @param dto SettingsDto containing id and email
	 * @param response The http response where to set the refresh token cookie
	 * @return The response
	 */
	@PutMapping("/email")
	public ResponseEntity<AuthenticationResponse> email(
            @CurrentUser AuthUser user,
            @RequestBody @Validated(EmailValidationGroup.class) SettingsDto dto,
            HttpServletResponse response
    ) {
		// If user with email already exists and is different from logged-in user,
		// then this is a conflict
		boolean hasConflict = userService.findByEmail(dto.getEmail())
				.filter(userExists -> !userExists.getId().equals(user.getId()))
				.isPresent();

		if ( hasConflict ) {
			return ResponseEntity
					.status(HttpStatus.CONFLICT)
                    .build();
		}

		User userDb = userService.findOne(user.getId());
		userDb.getCredentials().setEmail(dto.getEmail().toLowerCase());
		userDb = userService.save(userDb);

        return authenticationService.nativeWebLogin(userDb, response);
	}

	/**
	 * Change user password
	 *
	 * @param user Logged in user
	 * @param dto SettingsDto containing id and password
	 * @param response The http response where to set the refresh token cookie
	 * @return The response
	 */
	@PutMapping("/password")
	public ResponseEntity<AuthenticationResponse> password(
			@CurrentUser AuthUser user,
			@RequestBody
			@Validated(value = { PasswordChangeValidationGroup.class })
			ChangePasswordDto dto,
			HttpServletResponse response
	) {
		User userDb = userService.findOne(user.getId());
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
