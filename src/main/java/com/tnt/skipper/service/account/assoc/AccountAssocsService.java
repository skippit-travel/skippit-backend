package com.tnt.skipper.service.account.assoc;

import com.tnt.skipper.repository.account.assoc.AccountAreaGroupAssocRepository;
import com.tnt.skipper.repository.account.assoc.AccountLanguageAssocRepository;
import com.tnt.skipper.repository.account.assoc.AccountTypeAssocRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 *
 * @author TnT
 *
 */
@Service(AccountAssocsService.SPRING_KEY)
@Transactional(propagation= Propagation.REQUIRED)
public class AccountAssocsService {
	public static final String SPRING_KEY = "com.tnt.skipper.service.account.business.assoc.AccountAssocsService";

	private final Logger logger = LoggerFactory.getLogger(AccountAssocsService.class);

	private final AccountTypeAssocRepository accountTypeAssocRepo;
	private final AccountLanguageAssocRepository accountLanguageAssocRepo;
	private final AccountAreaGroupAssocRepository accountAreaGroupAssocRepo;

	/**
	 * Constructor
	 *
	 * @param accountTypeAssocRepo AccountTypeAssocRepository
	 * @param accountLanguageAssocRepo AccountLanguageAssocRepository
	 * @param accountAreaGroupAssocRepo AccountAreaGroupAssocRepository
	 */
	@Autowired
	public AccountAssocsService(
			AccountTypeAssocRepository accountTypeAssocRepo,
			AccountLanguageAssocRepository accountLanguageAssocRepo,
			AccountAreaGroupAssocRepository accountAreaGroupAssocRepo
	) {
		this.accountTypeAssocRepo = accountTypeAssocRepo;
		this.accountLanguageAssocRepo = accountLanguageAssocRepo;
		this.accountAreaGroupAssocRepo = accountAreaGroupAssocRepo;
	}

	/**
	 * Delete old associations
	 *
	 * @param account Account for which to delete associations
	 */
	public void deleteAssociations(Long account) {
		accountTypeAssocRepo.deleteAllByAccountId(account);
		accountLanguageAssocRepo.deleteAllByAccountId(account);
		accountAreaGroupAssocRepo.deleteAllByAccountId(account);
	}
}
