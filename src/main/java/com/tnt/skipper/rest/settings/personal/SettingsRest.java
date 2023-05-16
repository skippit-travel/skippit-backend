package com.tnt.skipper.rest.settings.personal;

import com.tnt.skipper.security.model.AuthUser;
import com.tnt.skipper.security.utils.CurrentUser;
import com.tnt.skipper.dto.SettingsDto;
import com.tnt.skipper.dto.auth.ChangePasswordDto;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.model.user.UserDetails;
import com.tnt.skipper.security.model.AuthenticationError;
import com.tnt.skipper.security.model.AuthenticationResponse;
import com.tnt.skipper.security.service.AuthenticationService;
import com.tnt.skipper.service.user.UserDetailsService;
import com.tnt.skipper.service.user.UserService;
import com.tnt.skipper.transform.TransformUser;
import com.tnt.skipper.validation.settings.PasswordChangeValidationGroup;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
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
public class SettingsRest {

	private final UserService userService;
	private final AuthenticationService authenticationService;
	private final PasswordEncoder passwordEncoder;
	private final UserDetailsService userDetailsService;

	/**
	 * Constructor
	 *
	 * @param userService UserService
	 * @param authenticationService LoginService
	 * @param passwordEncoder PasswordEncoder
	 * @param userDetailsService UserDetailsService
	 */
	@Autowired
	public SettingsRest(
			UserService userService,
			AuthenticationService authenticationService,
			PasswordEncoder passwordEncoder,
			UserDetailsService userDetailsService
	) {
		super();
		this.userService = userService;
		this.authenticationService = authenticationService;
		this.passwordEncoder = passwordEncoder;
		this.userDetailsService = userDetailsService;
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
	public ResponseEntity<AuthenticationResponse> name(@CurrentUser AuthUser user, @RequestBody SettingsDto dto, HttpServletResponse response) {
		User userDb = userService.findOne(user.getId());
		UserDetails userDetails = userDb.getUserDetails();
		userDetails.setFirstName(dto.getFirstName());
		userDetails.setLastName(dto.getLastName());
		userDetails = userDetailsService.save(userDetails);

		userDb.setUserDetails(userDetails);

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
	public ResponseEntity<AuthenticationResponse> email(@CurrentUser AuthUser user, @RequestBody SettingsDto dto, HttpServletResponse response) {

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
