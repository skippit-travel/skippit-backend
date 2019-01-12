package com.tnt.skipper.rest.account.business;

import com.tnt.skipper.dto.account.business.BusinessAccountDto;
import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.account.business.BusinessAccountService;
import com.tnt.skipper.service.auth.LoginService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.common.OAuth2AccessToken;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skipper.rest.base-url}/business-account")
public class BusinessAccountRest {

	private Logger logger = LoggerFactory.getLogger(BusinessAccountRest.class);

	private LoginService loginService;
	private BusinessAccountService businessAccountService;

	/**
	 * Constructor
	 *
	 * @param businessAccountService
	 */
	@Autowired
	public BusinessAccountRest(LoginService loginService, BusinessAccountService businessAccountService) {
		this.loginService = loginService;
		this.businessAccountService = businessAccountService;
	}

	/**
	 *
	 * @param user
	 * @return
	 */
	@GetMapping
	public ResponseEntity<?> get(@AuthenticationPrincipal User user) {
		// TODO: Add first and last names
		BusinessAccount account = businessAccountService.findBusinessAccountByUser(user.getId());
		return ResponseEntity.ok(account.toDto());
	}

	/**
	 *
	 * @param user
	 * @param dto
	 * @return
	 */
	@PostMapping
	public ResponseEntity<?> post(@AuthenticationPrincipal User user, @Valid @RequestBody BusinessAccountDto dto) {
		logger.info("Creating account for user: " + user.getEmail());

		// Create new account with associations
		BusinessAccount account = businessAccountService.createAccount(user, dto);

		// Create new access token after completing profile
		OAuth2AccessToken jwtToken = loginService.nativeWebLogin(user);

		// Send the response
		return new ResponseEntity<>(jwtToken, HttpStatus.CREATED);
	}

	/**
	 *
	 * @param user
	 * @param dto
	 * @return
	 */
	@PutMapping
	public ResponseEntity<?> put(@AuthenticationPrincipal User user, @Valid @RequestBody BusinessAccountDto dto) {

		// Update account values and associations
		businessAccountService.updateAccount(dto);

		// Send the response
		return new ResponseEntity<>(HttpStatus.OK, HttpStatus.OK);
	}

	/**
	 *
	 * @param user
	 * @return
	 */
	@DeleteMapping
	public ResponseEntity<?> delete(@AuthenticationPrincipal User user) {

		// Delete account, associations and user
		businessAccountService.deleteAccount(user);

		// Send the response
		return new ResponseEntity<>(HttpStatus.OK, HttpStatus.OK);
	}

	/**
	 *
	 * @param user
	 * @param id
	 * @return
	 */
	@DeleteMapping(value = "/{id}")
	public ResponseEntity<?> delete(@AuthenticationPrincipal User user, @PathVariable Long id) {

		// Delete account and associations
		businessAccountService.deleteAccount(id);

		// Send the response
		return new ResponseEntity<>(HttpStatus.OK, HttpStatus.OK);
	}
}
