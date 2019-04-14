package com.tnt.skipper.rest.user;

import com.tnt.skipper.dto.SettingsDto;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.model.user.UserDetails;
import com.tnt.skipper.service.auth.LoginService;
import com.tnt.skipper.service.user.UserDetailsService;
import com.tnt.skipper.service.user.UserService;
import com.tnt.skipper.transform.TransformUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.common.OAuth2AccessToken;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.ZoneId;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skipper.rest.base-url}/me")
public class MeRest {

	private UserService userService;
	private LoginService loginService;
	private PasswordEncoder passwordEncoder;
	private UserDetailsService userDetailsService;

	/**
	 * Constructor
	 *
	 * @param userService
	 */
	@Autowired
	public MeRest(UserService userService, LoginService loginService, PasswordEncoder passwordEncoder, UserDetailsService userDetailsService) {
		super();
		this.userService = userService;
		this.loginService = loginService;
		this.passwordEncoder = passwordEncoder;
		this.userDetailsService = userDetailsService;
	}

	/**
	 *
	 * @param user
	 * @return
	 */
	@GetMapping("/settings")
	public ResponseEntity<?> settings(@AuthenticationPrincipal User user) {
		User userDb = userService.findOne(user.getId());
		return ResponseEntity.ok(TransformUser.settingsToDto(user));
	}

	/**
	 *
	 * @param user
	 * @param dto
	 * @return
	 */
	@PutMapping("/name")
	public ResponseEntity<?> name(@AuthenticationPrincipal User user, @RequestBody SettingsDto dto) {
		User userDb = userService.findOne(user.getId());
		UserDetails userDetails = userDb.getUserDetails();
		userDetails.setFirstName(dto.getFirstName());
		userDetails.setLastName(dto.getLastName());
		userDetails = userDetailsService.save(userDetails);

		userDb.setUserDetails(userDetails);

		OAuth2AccessToken jwt = loginService.nativeWebLogin(userDb);
		return ResponseEntity.ok(jwt);
	}

	/**
	 *
	 * @param user
	 * @param dto
	 * @return
	 */
	@PutMapping("/email")
	public ResponseEntity<?> email(@AuthenticationPrincipal User user, @RequestBody SettingsDto dto) {
		User userDb = userService.findOne(user.getId());
		userDb.setEmail(dto.getEmail());
		userDb = userService.save(userDb);

		OAuth2AccessToken jwt = loginService.nativeWebLogin(userDb);
		return ResponseEntity.ok(jwt);
	}

	/**
	 *
	 * @param user
	 * @param dto
	 * @return
	 */
	@PutMapping("/password")
	public ResponseEntity<?> password(@AuthenticationPrincipal User user, @RequestBody SettingsDto dto) {
		User userDb = userService.findOne(user.getId());
		userDb.setPassword(passwordEncoder.encode(dto.getPasswordNew()));
		userDb.setPasswordLastChanged(LocalDate.now(ZoneId.of("UTC")));
		userDb = userService.save(userDb);

		OAuth2AccessToken jwt = loginService.nativeWebLogin(userDb);
		return ResponseEntity.ok(jwt);
	}
}
