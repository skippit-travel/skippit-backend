package com.tnt.skipper.service.account.business;

import com.tnt.skipper.dto.account.business.BusinessAccountDto;
import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.account.business.assoc.UserBusinessAccountAssoc;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.repository.account.business.BusinessAccountRepository;
import com.tnt.skipper.repository.account.business.assoc.UserBusinessAccountAssocRepository;
import com.tnt.skipper.repository.user.UserRepository;
import com.tnt.skipper.service.AbstractService;
import com.tnt.skipper.service.account.business.assoc.BusinessAccountAssocsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

/**
 *
 * @author TnT
 *
 */
@Service(BusinessAccountService.SPRING_KEY)
public class BusinessAccountService extends AbstractService<BusinessAccount, BusinessAccountRepository> {
	public static final String SPRING_KEY = "com.tnt.skipper.service.account.business.BusinessAccountService";

	private Logger logger = LoggerFactory.getLogger(this.getClass());

	private UserRepository userRepo;
	private BusinessAccountRepository businessAccountRepo;
	private UserBusinessAccountAssocRepository userAccountAssocRepo;
	private BusinessAccountAssocsService businessAccountAssocsService;


	/**
	 * Constructor
	 *
	 * @param repo
	 * @param userRepo
	 * @param businessAccountRepo
	 * @param userAccountAssocRepo
	 * @param businessAccountAssocsService
	 */
	@Autowired
	public BusinessAccountService(
			BusinessAccountRepository repo,
			UserRepository userRepo,
			BusinessAccountRepository businessAccountRepo,
			UserBusinessAccountAssocRepository userAccountAssocRepo,
			BusinessAccountAssocsService businessAccountAssocsService) {
		super(repo);
		this.userRepo = userRepo;
		this.businessAccountRepo = businessAccountRepo;
		this.userAccountAssocRepo = userAccountAssocRepo;
		this.businessAccountAssocsService = businessAccountAssocsService;
	}

	/**
	 *
	 * @return
	 */
	public Page<BusinessAccount> getAllActive(int page, int size) {
//		return getRepo().findAllByStatus(Status.ACTIVE);

		Sort sort = Sort.by(Sort.Direction.ASC, "insertedAt");
		Pageable pageable = PageRequest.of(page, size, sort);

		return getRepo().findAll(pageable);
	}

	/**
	 *
	 * @param id
	 * @return
	 */
	public BusinessAccount findBusinessAccountByUser(Long id) {
		UserBusinessAccountAssoc assoc = userAccountAssocRepo.findByUserId(id);
		if ( assoc != null ) return assoc.getAccount();
		return null;
	}

	/**
	 * Create new BusinessAccount with associations
	 *
	 * @param user
	 * @param dto
	 * @return
	 */
	public BusinessAccount createAccount(User user, BusinessAccountDto dto) {

		// Save new BusinessAccount
		BusinessAccount account = save(new BusinessAccount(dto));
		logger.info("Created skipper account with id: " + account.getId());

		// Save new User - Skipper association
		UserBusinessAccountAssoc ubaAssoc = new UserBusinessAccountAssoc(user, account);
		userAccountAssocRepo.save(ubaAssoc);
		logger.info("Created association between user: " + user.getId() + " and skipper account: " + account.getId() + " with assoc id: " + ubaAssoc.getId());

		// Create associations with Licences, Languages, Characters and WorkingAreas
		businessAccountAssocsService.createAssociations(account, dto);

		// Return new BusinessAccount
		return account;
	}

	/**
	 * Update account values and associations
	 *
	 * @param dto
	 */
	public void updateAccount(BusinessAccountDto dto) {

		// Get the account by id and copy values from dto
		BusinessAccount account = findOne(dto.getId());
		account.fromDto(dto);
		save(account);

		// Update Associations
		businessAccountAssocsService.updateAssociations(account, dto);
	}

	/**
	 * 1. Delete account associations
	 * 2. Delete user - account association
	 * 3. Delete account
	 * 4. Delete user
	 *
	 * @param user
	 */
	public void deleteAccount(User user) {
		UserBusinessAccountAssoc userAccountAssoc = userAccountAssocRepo.findByUserId(user.getId());
		deleteAccount(userAccountAssoc.getAccount().getId());
		userRepo.markDeleted(user.getId());
	}

	/**
	 * 1. Delete account associations
	 * 2. Delete user - account association
	 * 3. Delete account
	 *
	 * @param accountId
	 */
	public void deleteAccount(Long accountId) {
		businessAccountAssocsService.deleteAssociations(accountId);
		userAccountAssocRepo.markDeleteByAccountId(accountId);
		businessAccountRepo.markDeleted(accountId);
	}
}
