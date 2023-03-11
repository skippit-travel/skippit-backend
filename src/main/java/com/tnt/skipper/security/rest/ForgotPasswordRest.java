package com.tnt.skipper.security.rest;

import com.tnt.skipper.dto.auth.ChangePasswordDto;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.email.EmailFacade;
import com.tnt.skipper.service.user.UserService;
import com.tnt.skipper.validation.settings.PasswordForgotValidationGroup;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

/**
 * @author TnT
 */
@RestController
@RequestMapping(value = "${skippit.rest.authentication-url}/forgot")
public class ForgotPasswordRest {

	private final EmailFacade emailFacade;
	private final UserService userService;
	private final PasswordEncoder passwordEncoder;

	/**
	 * Constructor
	 *
	 * @param emailFacade EmailFacade
	 * @param userService UserService
	 * @param passwordEncoder PasswordEncoder
	 */
	@Autowired
	public ForgotPasswordRest(
			EmailFacade emailFacade,
			UserService userService,
			PasswordEncoder passwordEncoder
	) {
		this.emailFacade = emailFacade;
		this.userService = userService;
		this.passwordEncoder = passwordEncoder;
	}

	/**
	 * Forgot Password endpoint
	 *
	 * @param email Email for which to reset password
	 * @return Forgot password response
	 */
	@PostMapping
	public ResponseEntity<Object> forgotPassword(@RequestBody String email) {

		// Find the postgres User
		Optional<User> user = userService.findByEmail(email);
		if ( user.isEmpty() ) {
			return ResponseEntity
					.status(HttpStatus.NOT_FOUND)
					.body("");
		}

		user.ifPresent(u -> {
			// Generate forgot password token and save user
			u.setForgotPasswordToken(UUID.randomUUID().toString());
			userService.save(u);

			// send forgot password email to user
			emailFacade.sendForgotPassword(
					u.getCredentials().getEmail(),
					u.getUserDetails().getFirstName(),
					u.getForgotPasswordToken()
			);
		});

		return ResponseEntity.ok("");
	}

	/**
	 *
	 * @param dto New password dto
	 * @return The forgot password change response
	 */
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

		Optional<User> user = userService.findByForgotPasswordToken(dto.getToken());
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
			// Set new password and save user
			u.setForgotPasswordToken(null);
			u.getCredentials().setPassword(passwordEncoder.encode(dto.getPasswordNew()));
			u = userService.save(u);

			// Send password changed email
			emailFacade.sendPasswordChanged(
					u.getCredentials().getEmail(),
					u.getUserDetails().getFirstName()
			);
		});

		return ResponseEntity.ok("");
	}
}
