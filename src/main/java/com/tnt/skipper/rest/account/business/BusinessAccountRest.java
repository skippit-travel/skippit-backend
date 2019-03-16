package com.tnt.skipper.rest.account.business;

import com.tnt.skipper.dto.account.business.EditBusinessAccountDto;
import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.account.business.BusinessAccountService;
import com.tnt.skipper.service.auth.LoginService;
import com.tnt.skipper.validation.account.business.BusinessAccountBasicsValidation;
import com.tnt.skipper.validation.account.business.BusinessAccountCharacterValidation;
import com.tnt.skipper.validation.account.business.BusinessAccountCharacteristicsValidation;
import com.tnt.skipper.validation.account.business.BusinessAccountLicenceValidation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.common.OAuth2AccessToken;
import org.springframework.validation.annotation.Validated;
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
		return ResponseEntity.ok(businessAccountService.getEditDtoByUser(user.getId()));
	}

	/**
	 *
	 * @param user
	 * @param dto
	 * @return
	 */
	@PostMapping
	public ResponseEntity<?> post(@AuthenticationPrincipal User user, @Valid @RequestBody EditBusinessAccountDto dto) {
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
	public ResponseEntity<?> put(@AuthenticationPrincipal User user, @Valid @RequestBody EditBusinessAccountDto dto) {

		// Update account values and associations
		businessAccountService.updateAccount(dto);

		// Send the response
		return new ResponseEntity<>(HttpStatus.OK, HttpStatus.OK);
	}

	/**
	 * Step 1 - Basics
	 * @param user
	 * @param dto
	 * @return
	 */
	@PutMapping(value = "/basics")
	public ResponseEntity<?> basics(@AuthenticationPrincipal User user, @Validated({ BusinessAccountBasicsValidation.class }) @RequestBody EditBusinessAccountDto dto) {

		// Update account basics
		businessAccountService.updateBasics(user, dto);

		// Send the response
		return ResponseEntity.ok(HttpStatus.OK);
	}

	/**
	 * Step 3 - Characteristics
	 *
	 * @param user
	 * @param dto
	 * @return
	 */
	@PutMapping(value = "/characteristics")
	public ResponseEntity<?> characteristics(@AuthenticationPrincipal User user, @Validated({ BusinessAccountCharacteristicsValidation.class }) @RequestBody EditBusinessAccountDto dto) {

		// Update account characteristics
		businessAccountService.updateCharacteristics(dto);

		// Send the response
		return ResponseEntity.ok(HttpStatus.OK);
	}

	/**
	 * Step 4 - Licence
	 * @param user
	 * @param dto
	 * @return
	 */
	@PutMapping(value = "/licence")
	public ResponseEntity<?> licence(@AuthenticationPrincipal User user, @Validated({ BusinessAccountLicenceValidation.class }) @RequestBody EditBusinessAccountDto dto) {

		// Update account licence
		businessAccountService.updateLicence(dto);

		// Send the response
		return ResponseEntity.ok(HttpStatus.OK);
	}

	/**
	 * Step 5 - Character
	 *
	 * @param user
	 * @param dto
	 * @return
	 */
	@PutMapping(value = "/character")
	public ResponseEntity<?> character(@AuthenticationPrincipal User user, @Validated({ BusinessAccountCharacterValidation.class }) @RequestBody EditBusinessAccountDto dto) {

		// Update account character
		businessAccountService.updateCharacter(dto);

		// Send the response
		return ResponseEntity.ok(HttpStatus.OK);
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
