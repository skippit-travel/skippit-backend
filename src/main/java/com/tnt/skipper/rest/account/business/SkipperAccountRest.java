package com.tnt.skipper.rest.account.business;

import com.tnt.skipper.model.account.business.SkipperAccount;
import com.tnt.skipper.model.account.business.UserBusinessAccountAssoc;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.account.business.SkipperAccountService;
import com.tnt.skipper.service.account.business.UserBusinessAccountAssocService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
    private UserBusinessAccountAssocService userAccountAssocService;

    /**
     * Constructor
     *
     * @param skipperAccountService
     */
    @Autowired
    public SkipperAccountRest(
            SkipperAccountService skipperAccountService,
            UserBusinessAccountAssocService userAccountAssocService) {
        this.skipperAccountService = skipperAccountService;
        this.userAccountAssocService = userAccountAssocService;
    }

    /**
     *
     * @param user
     * @param account
     * @return
     */
    @PostMapping
    public ResponseEntity<?> post(@AuthenticationPrincipal User user, @RequestBody SkipperAccount account) {
        logger.info("Creating account for user: " + user.getEmail());

        // Save new Skipper account
        account = skipperAccountService.save(account);

        // Save new User - Skipper association
        UserBusinessAccountAssoc assoc = new UserBusinessAccountAssoc(user, account);
        userAccountAssocService.save(assoc);

        // Send the response
        return new ResponseEntity<>(account.getId(), HttpStatus.CREATED);
    }
}
