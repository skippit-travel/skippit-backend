package com.tnt.skipper.service.listing;

import com.tnt.skipper.dto.account.business.AccountDto;
import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.model.account.assoc.UserAccountAssoc;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.repository.account.assoc.UserAccountAssocRepository;
import com.tnt.skipper.service.account.AccountService;
import com.tnt.skipper.transform.TransformAccount;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.HashSet;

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
	private final UserAccountAssocRepository userAccountAssocRepository;

	/**
	 * Constructor
	 *
	 * @param accountService BusinessAccountService
	 * @param userAccountAssocRepository UserAccountAssocRepository
	 */
	@Autowired
	public ProfileListingFacade(
			AccountService accountService,
			UserAccountAssocRepository userAccountAssocRepository
	) {
		this.accountService = accountService;
		this.userAccountAssocRepository = userAccountAssocRepository;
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
		UserAccountAssoc userAccountAssoc = userAccountAssocRepository.findByUserId(user.getId());
		Account accountOld = userAccountAssoc != null
				? userAccountAssoc.getAccount()
				: new Account();

		// Copy values from dto to account
		Account account = TransformAccount.copyFromDto(dto, accountOld);
		account.setUsers(new HashSet<>(Collections.singleton(user)));
		account = accountService.save(account);
		logger.info("Update account with id: {}", account.getId());

		return account;
	}

	/**
	 * Edit account bio
	 * @param user User id
	 * @param bio New bio
	 */
	public void editBio(Long user, String bio) {
		var userAccountAssoc = userAccountAssocRepository.findByUserId(user);
		var account = userAccountAssoc.getAccount();

		account.setBio(StringUtils.trimWhitespace(bio));
		accountService.save(account);
	}
}
