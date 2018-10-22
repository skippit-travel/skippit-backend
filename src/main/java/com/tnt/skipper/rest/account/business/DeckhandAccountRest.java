package com.tnt.skipper.rest.account.business;

import com.tnt.skipper.dto.account.business.DeckhandAccountDto;
import com.tnt.skipper.dto.account.business.SkipperAccountDto;
import com.tnt.skipper.model.account.business.DeckhandAccount;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.account.business.DeckhandAccountService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skipper.rest.base-url}/account/deckhand")
public class DeckhandAccountRest {
	private Logger logger = LoggerFactory.getLogger(DeckhandAccountRest.class);

	private DeckhandAccountService deckhandAccountService;

	/**
	 * Constructor
	 *
	 * @param deckhandAccountService
	 */
	@Autowired
	public DeckhandAccountRest(DeckhandAccountService deckhandAccountService) {
		this.deckhandAccountService = deckhandAccountService;
	}

	/**
	 * Get all Skipper accounts
	 *
	 * @return
	 */
	@GetMapping
	public ResponseEntity<?> getAll() {
		List<DeckhandAccount> accounts = deckhandAccountService.findAll();

		return new ResponseEntity<>(accounts, HttpStatus.OK);
	}

	/**
	 *
	 * @param user
	 * @param dto
	 * @return
	 */
	@PostMapping
	public ResponseEntity<?> post(@AuthenticationPrincipal User user, @Valid @RequestBody DeckhandAccountDto dto) {
		logger.info("Creating account for user: " + user.getEmail());

		// Create new account with associations
		DeckhandAccount account = deckhandAccountService.createAccount(user, dto);

		// Send the response
		return new ResponseEntity<>(account.getId(), HttpStatus.CREATED);
	}

	/**
	 *
	 * @param user
	 * @param dto
	 * @return
	 */
	public ResponseEntity put(@AuthenticationPrincipal User user, @Valid @RequestBody SkipperAccountDto dto) {

		// Update account values and associations
		deckhandAccountService.updateAccount(user, dto);

		// Send the response
		return new ResponseEntity<>(HttpStatus.OK);
	}
}
