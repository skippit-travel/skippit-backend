package com.tnt.skipper.service.listing;

import com.tnt.skipper.dto.account.business.BusinessAccountDto;
import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.account.business.assoc.UserBusinessAccountAssoc;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.account.business.BusinessAccountService;
import com.tnt.skipper.service.account.business.assoc.BusinessAccountAssocsService;
import com.tnt.skipper.service.account.business.assoc.UserBusinessAccountAssocService;
import com.tnt.skipper.transform.TransformBusinessAccount;
import com.tnt.skipper.utils.ListUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service(ProfileListingFacade.SPRING_KEY)
public class ProfileListingFacade {
	public static final String SPRING_KEY = "com.tnt.skipper.service.listing.ProfileListingFacade";
	private final Logger logger = LoggerFactory.getLogger(ProfileListingFacade.class);

	private final BusinessAccountService businessAccountService;
	private final BusinessAccountAssocsService businessAccountAssocsService;
	private final UserBusinessAccountAssocService userBusinessAccountAssocService;

	/**
	 * Constructor
	 *
	 * @param businessAccountService BusinessAccountService
	 * @param businessAccountAssocsService BusinessAccountAssocsService
	 * @param userBusinessAccountAssocService UserBusinessAccountAssocService
	 */
	@Autowired
	public ProfileListingFacade(
			BusinessAccountService businessAccountService,
			BusinessAccountAssocsService businessAccountAssocsService,
			UserBusinessAccountAssocService userBusinessAccountAssocService
	) {
		this.businessAccountService = businessAccountService;
		this.businessAccountAssocsService = businessAccountAssocsService;
		this.userBusinessAccountAssocService = userBusinessAccountAssocService;
	}

	/**
	 *
	 * @param user Logged in user
	 * @param dto Business account values to save
	 * @return The updated business account
	 */
	public BusinessAccount saveProfile(User user, BusinessAccountDto dto) {

		// Get the account from database
		UserBusinessAccountAssoc userAccountAssoc = userBusinessAccountAssocService.findByUserId(user.getId());
		BusinessAccount account = userAccountAssoc != null
				? userAccountAssoc.getAccount()
				: new BusinessAccount();

		// Copy values from dto to account
		TransformBusinessAccount.copyFromDto(dto, account);
		account = businessAccountService.save(account);
		logger.info("Update business account with id: {}", account.getId());

		// If account id null associate new business account with user
		if ( userAccountAssoc == null ) {
			UserBusinessAccountAssoc ubaAssoc = new UserBusinessAccountAssoc(user, account);
			userBusinessAccountAssocService.save(ubaAssoc);
			logger.info("Created association between user: {} and skipper account: {} with assoc id: {}", user.getId(), account.getId(), ubaAssoc.getId());
		}

		if ( !ListUtils.isEmpty(dto.getTypes()) ) {
			businessAccountAssocsService.updateTypeAssociations(account, dto.getTypes());
		}
		if ( !ListUtils.isEmpty(dto.getLanguages()) ) {
			businessAccountAssocsService.updateLanguageAssociations(account, dto.getLanguages());
		}
		if ( !ListUtils.isEmpty(dto.getAreaGroups()) ) {
			businessAccountAssocsService.updateAreaGroupAssociations(account, dto.getAreaGroups());
		}
		if ( !ListUtils.isEmpty(dto.getLicences()) ) {
			businessAccountAssocsService.updateLicenceAssociations(account, dto.getLicences());
		}

		return account;
	}
}
