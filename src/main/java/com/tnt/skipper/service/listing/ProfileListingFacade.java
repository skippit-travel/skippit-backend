package com.tnt.skipper.service.listing;

import com.tnt.skipper.dto.account.business.AccountDto;
import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.model.account.assoc.UserAccountAssoc;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.account.AccountService;
import com.tnt.skipper.service.account.assoc.AccountAssocsService;
import com.tnt.skipper.service.account.assoc.UserAccountAssocService;
import com.tnt.skipper.transform.TransformAccount;
import com.tnt.skipper.utils.ListUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author TnT
 *
 */
@Service(ProfileListingFacade.SPRING_KEY)
public class ProfileListingFacade {
	public static final String SPRING_KEY = "com.tnt.skipper.service.listing.ProfileListingFacade";
	private final Logger logger = LoggerFactory.getLogger(ProfileListingFacade.class);

	private final AccountService accountService;
	private final AccountAssocsService accountAssocsService;
	private final UserAccountAssocService userAccountAssocService;

	/**
	 * Constructor
	 *
	 * @param accountService BusinessAccountService
	 * @param accountAssocsService BusinessAccountAssocsService
	 * @param userAccountAssocService UserBusinessAccountAssocService
	 */
	@Autowired
	public ProfileListingFacade(
			AccountService accountService,
			AccountAssocsService accountAssocsService,
			UserAccountAssocService userAccountAssocService
	) {
		this.accountService = accountService;
		this.accountAssocsService = accountAssocsService;
		this.userAccountAssocService = userAccountAssocService;
	}

	/**
	 *
	 * @param id The id of account to get
	 * @return The AccountDto fetched
	 */
	public AccountDto get(Long id) {
		Account account = accountService.getByUser(id);
		return TransformAccount.toDto(account);
	}

	/**
	 *
	 * @param user Logged in user
	 * @param dto Business account values to save
	 * @return The updated business account
	 */
	public Account saveProfile(User user, AccountDto dto) {

		// Get the account from database
		UserAccountAssoc userAccountAssoc = userAccountAssocService.findByUserId(user.getId());
		Account accountOld = userAccountAssoc != null
				? userAccountAssoc.getAccount()
				: new Account();

		// Copy values from dto to account
		Account account = TransformAccount.copyFromDto(dto, accountOld);
		account = accountService.save(account);
		logger.info("Update business account with id: {}", account.getId());

		// If account id null associate new business account with user
		if ( userAccountAssoc == null ) {
			UserAccountAssoc ubaAssoc = new UserAccountAssoc(user, account);
			userAccountAssocService.save(ubaAssoc);
			logger.info("Created association between user: {} and skipper account: {} with assoc id: {}", user.getId(), account.getId(), ubaAssoc.getId());
		}

		if ( !ListUtils.isEmpty(dto.getTypes()) ) {
			accountAssocsService.updateTypeAssociations(account, dto.getTypes());
		}
		if ( !ListUtils.isEmpty(dto.getLanguages()) ) {
			accountAssocsService.updateLanguageAssociations(account, dto.getLanguages());
		}
		if ( !ListUtils.isEmpty(dto.getAreaGroups()) ) {
			accountAssocsService.updateAreaGroupAssociations(account, dto.getAreaGroups());
		}
		if ( !ListUtils.isEmpty(dto.getLicences()) ) {
			accountAssocsService.updateLicenceAssociations(account, dto.getLicences());
		}

		return account;
	}
}
