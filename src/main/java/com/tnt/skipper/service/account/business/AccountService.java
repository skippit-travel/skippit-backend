package com.tnt.skipper.service.account.business;

import com.tnt.skipper.dto.account.business.BusinessAccountDto;
import com.tnt.skipper.dto.search.Filters;
import com.tnt.skipper.model.account.business.Account;
import com.tnt.skipper.model.account.business.assoc.UserBusinessAccountAssoc;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.repository.account.business.AccountRepository;
import com.tnt.skipper.repository.account.business.assoc.UserBusinessAccountAssocRepository;
import com.tnt.skipper.repository.user.UserRepository;
import com.tnt.skipper.service.AbstractService;
import com.tnt.skipper.service.account.business.assoc.BusinessAccountAssocsService;
import com.tnt.skipper.specifications.base.BaseModelSpecs;
import com.tnt.skipper.specifications.search.account.business.SearchBusinessAccountSpecs;
import com.tnt.skipper.transform.TransformBusinessAccount;
import com.tnt.skipper.utils.DateUtils;
import com.tnt.skipper.utils.ListUtils;
import com.tnt.skipper.validation.account.business.BusinessAccountBasicsValidation;
import com.tnt.skipper.validation.account.business.BusinessAccountCharacteristicsValidation;
import com.tnt.skipper.validation.account.business.BusinessAccountLicenceValidation;
import com.tnt.skipper.validation.account.business.BusinessAccountPhotosValidation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import javax.validation.ConstraintViolation;
import javax.validation.Validator;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 *
 * @author TnT
 *
 */
@Service(AccountService.SPRING_KEY)
public class AccountService extends AbstractService<Account, AccountRepository> {
	public static final String SPRING_KEY = "com.tnt.skipper.service.account.business.AccountService";
	private final Logger logger = LoggerFactory.getLogger(AccountService.class);

	private final Validator validator;
	private final UserRepository userRepo;
	private final AccountRepository businessAccountRepo;
	private final UserBusinessAccountAssocRepository userAccountAssocRepo;
	private final BusinessAccountAssocsService businessAccountAssocsService;


	/**
	 * Constructor
	 *
	 * @param repo BusinessAccountRepository
	 * @param validator Validator
	 * @param userRepo UserRepository
	 * @param businessAccountRepo BusinessAccountRepository
	 * @param userAccountAssocRepo UserBusinessAccountAssocRepository
	 * @param businessAccountAssocsService BusinessAccountAssocsService
	 */
	@Autowired
	public AccountService(
			AccountRepository repo,
			Validator validator,
			UserRepository userRepo,
			AccountRepository businessAccountRepo,
			UserBusinessAccountAssocRepository userAccountAssocRepo,
			BusinessAccountAssocsService businessAccountAssocsService
	) {
		super(repo);
		this.validator = validator;
		this.userRepo = userRepo;
		this.businessAccountRepo = businessAccountRepo;
		this.userAccountAssocRepo = userAccountAssocRepo;
		this.businessAccountAssocsService = businessAccountAssocsService;
	}

	/**
	 *
	 * @param filters Search filters
	 * @param page Current page
	 * @param size Page size
	 * @return The search result
	 */
	public Page<BusinessAccountDto> search(Filters filters, Integer page, Integer size) {
		Sort sort = Sort.by(Sort.Direction.DESC, "insertedAt");
		Pageable pageable = PageRequest.of(page, size, sort);

		Specification<Account> specs = Specification.where(BaseModelSpecs.isActive());
		if ( filters != null ) {
			if ( !ListUtils.isEmpty(filters.getTypes()) ) {
				specs = specs.and(SearchBusinessAccountSpecs.hasTypes(filters.getTypes()));
			}
			if ( !ListUtils.isEmpty(filters.getLanguages()) ) {
				specs = specs.and(SearchBusinessAccountSpecs.speaks(filters.getLanguages()));
			}
			if ( !ListUtils.isEmpty(filters.getCharacters()) ) {
				specs = specs.and(SearchBusinessAccountSpecs.withCharacters(filters.getCharacters()));
			}
			if ( !ListUtils.isEmpty(filters.getWorkingAreas()) ) {
				specs = specs.and(SearchBusinessAccountSpecs.worksIn(filters.getWorkingAreas()));
			}
			if ( filters.getDays() != null ) {
				specs = specs.and(SearchBusinessAccountSpecs.daysRange(filters.getDays()));
			}
			if ( filters.getDate() != null ) {
				LocalDate start = filters.getDate();
				LocalDate stop = start.plusDays(filters.getDays() - 1);
				specs = specs.and(SearchBusinessAccountSpecs.available(DateUtils.getDateRange(start, stop)));
			}
		}

		Page<Account> baPage = getRepo().findAll(specs, pageable);
		return baPage.map(TransformBusinessAccount::toDtoMin);
	}

	/**
	 *
	 * @param id Business account id to fetch
	 * @return The business account
	 */
	public Account getActiveById(Long id) {
		return businessAccountRepo.findOneByIdAndStatus(id, Status.ACTIVE);
	}

	/**
	 *
	 * @param id Business account id to fetch
	 * @param days Days to check availability
	 * @return The business account
	 */
	public Account getActiveOverviewById(Long id, List<LocalDate> days) {

//		String ha = days.stream().map(d -> d.format(DateTimeFormatter.ISO_DATE)).collect(Collectors.joining(",", "(", ")"));
//		Object[] test = getRepo().getActiveOverviewById(id, ha);

		Specification<Account> specs = Specification
				.where(BaseModelSpecs.isActive())
				.and(BaseModelSpecs.withId(id))
				.and(SearchBusinessAccountSpecs.available(days));
		Optional<Account> account = getRepo().findOne(specs);

		return account.isPresent() ? account.get() : null;
	}

	/**
	 *
	 * @param id
	 * @param days
	 * @return
	 */
	public Long getBookAccountPrice(Long id, List<LocalDate> days) {
		return getRepo().getBookAccountPrice(id, days);
	}

	/**
	 *
	 * @param id
	 * @return
	 */
	public Account findByUser(Long id) {
		UserBusinessAccountAssoc assoc = userAccountAssocRepo.findByUserId(id);
		if ( assoc == null ) return null;
		return assoc.getAccount();
	}

	/**
	 *
	 * @param id
	 * @return
	 */
	public BusinessAccountDto getDtoByUser(Long id) {
		BusinessAccountDto dto = new BusinessAccountDto();

		Optional<User> user = userRepo.findById(id);
		if ( user.isPresent() && user.get().getUserDetails() != null ) {
			dto.setFirstName(user.get().getUserDetails().getFirstName());
			dto.setLastName(user.get().getUserDetails().getLastName());
		}

		UserBusinessAccountAssoc assoc = userAccountAssocRepo.findByUserId(id);
		if ( assoc == null ) return dto;

		return TransformBusinessAccount.setDto(dto, assoc.getAccount());
	}

	/**
	 *
	 * @param id
	 * @param status
	 */
	public void updateStatus(Long id, Status status) {
		getRepo().updateStatus(id, status);
	}

	/**
	 * Update account values and associations
	 *
	 * @param user User to associate with new account
	 * @param dto Account dto
	 * @return The updated account
	 */
	public Account updateBasics(User user, BusinessAccountDto dto) {

		// Get the account from database
		Account account = dto.getId() == null
				? new Account()
				: findOne(dto.getId());

		// Copy basics and save
		TransformBusinessAccount.copyFromDto(dto, account);
		account = save(account);
		logger.info("Update skipper account with id: {}", account.getId());

		// If account id null associate new account with user
		if ( dto.getId() == null ) {
			// Save new User - Skipper association
			UserBusinessAccountAssoc ubaAssoc = new UserBusinessAccountAssoc(user, account);
			userAccountAssocRepo.save(ubaAssoc);
			logger.info("Created association between user: {} and skipper account: {} with assoc id: {}", user.getId(), account.getId(), ubaAssoc.getId());
		}

		return account;
	}

	/**
	 * Update Characteristics
	 *
	 * @param dto
	 */
	public void updateCharacteristics(Account account, BusinessAccountDto dto) {
		businessAccountAssocsService.updateTypeAssociations(account, dto.getTypes());
		businessAccountAssocsService.updateLanguageAssociations(account, dto.getLanguages());
		businessAccountAssocsService.updateAreaGroupAssociations(account, dto.getAreaGroups());
	}

	/**
	 * Update Licence
	 *
	 * @param dto
	 */
	public void updateLicence(Account account, BusinessAccountDto dto) {
		businessAccountAssocsService.updateLicenceAssociations(account, dto.getLicences());
	}

	/**
	 * Update Character
	 *
	 * @param dto
	 */
	public void updateCharacter(Account account, BusinessAccountDto dto) {
		businessAccountAssocsService.updateCharactersAssociations(account, dto.getCharacters());
	}

	/**
	 *
	 * @param account
	 */
	public void validateAndUpdateStatus(Account account) {

		// Find user for account
		UserBusinessAccountAssoc assoc = userAccountAssocRepo.findByAccountId(account.getId());
		User user = assoc.getUser();

		// Transform entity to dto
		BusinessAccountDto dto = TransformBusinessAccount.toDto(account);
		dto.setFirstName(user.getUserDetails().getFirstName());
		dto.setLastName(user.getUserDetails().getLastName());

		// If no validation errors set status to ACTIVE
		Set<ConstraintViolation<BusinessAccountDto>> errors = validator.validate(
				dto,
				BusinessAccountBasicsValidation.class,
				BusinessAccountPhotosValidation.class,
				BusinessAccountLicenceValidation.class,
				BusinessAccountCharacteristicsValidation.class);
		if ( ListUtils.isEmpty(errors) ) {
			updateStatus(account.getId(), Status.ACTIVE);
		}
		else {
			updateStatus(account.getId(), Status.PENDING);
		}
	}

	/**
	 * 1. Delete account associations
	 * 2. Delete user - account association
	 * 3. Delete account
	 * 4. Delete user
	 *
	 * @param userId The user to be deleted along with their account
	 */
	public void deleteAccountByUser(Long userId) {
		UserBusinessAccountAssoc userAccountAssoc = userAccountAssocRepo.findByUserId(userId);
		deleteAccount(userAccountAssoc.getAccount().getId());
		userRepo.markDeleted(userId);
	}

	/**
	 * 1. Delete account associations
	 * 2. Delete user - account association
	 * 3. Delete account
	 *
	 * @param accountId The account to be deleted
	 */
	public void deleteAccount(Long accountId) {
		businessAccountAssocsService.deleteAssociations(accountId);
		userAccountAssocRepo.markDeleteByAccountId(accountId);
		businessAccountRepo.markDeleted(accountId);
	}
}
