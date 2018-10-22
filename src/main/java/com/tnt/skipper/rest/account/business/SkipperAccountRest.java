package com.tnt.skipper.rest.account.business;

import com.tnt.skipper.dto.account.business.SkipperAccountDto;
import com.tnt.skipper.model.account.business.SkipperAccount;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.account.business.SkipperAccountService;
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
@RequestMapping(value = "${skipper.rest.base-url}/account/skippers")
public class SkipperAccountRest {

    private Logger logger = LoggerFactory.getLogger(SkipperAccountRest.class);

    private SkipperAccountService skipperAccountService;

    /**
     * Constructor
     *
     * @param skipperAccountService
     */
    @Autowired
    public SkipperAccountRest(
            SkipperAccountService skipperAccountService) {
        this.skipperAccountService = skipperAccountService;
    }

    /**
     * Get all Skipper accounts
     *
     * @return
     */
    @GetMapping
    public ResponseEntity<?> getAll() {
        List<SkipperAccount> accounts = skipperAccountService.findAll();

        return new ResponseEntity<>(accounts, HttpStatus.OK);
    }

    /**
     *
     * @param user
     * @param dto
     * @return
     */
    @PostMapping
    public ResponseEntity<?> post(@AuthenticationPrincipal User user, @Valid @RequestBody SkipperAccountDto dto) {
        logger.info("Creating account for user: " + user.getEmail());

        // Create new account with associations
        SkipperAccount account = skipperAccountService.createAccount(user, dto);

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
    	skipperAccountService.updateAccount(user, dto);

        // Send the response
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
