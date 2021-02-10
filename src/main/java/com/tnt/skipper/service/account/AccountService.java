package com.tnt.skipper.service.account;

import com.tnt.skipper.dto.account.business.AccountDto;
import com.tnt.skipper.dto.account.business.AccountTeaserDto;
import com.tnt.skipper.dto.search.Filters;
import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.model.account.assoc.UserAccountAssoc;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.repository.account.AccountRepository;
import com.tnt.skipper.repository.account.assoc.UserAccountAssocRepository;
import com.tnt.skipper.service.AbstractService;
import com.tnt.skipper.service.account.assoc.AccountAssocsService;
import com.tnt.skipper.specifications.base.BaseModelSpecs;
import com.tnt.skipper.specifications.search.SearchAccountSpecs;
import com.tnt.skipper.transform.TransformAccount;
import com.tnt.skipper.utils.DateUtils;
import com.tnt.skipper.utils.ListUtils;
import com.tnt.skipper.validation.account.AccountBasicsValidation;
import com.tnt.skipper.validation.account.AccountCharacteristicsValidation;
import com.tnt.skipper.validation.account.AccountLicenceValidation;
import com.tnt.skipper.validation.account.AccountPhotosValidation;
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
	private final AccountRepository businessAccountRepo;
	private final UserAccountAssocRepository userAccountAssocRepo;
	private final AccountAssocsService accountAssocsService;


	/**
	 * Constructor
	 *
	 * @param repo BusinessAccountRepository
	 * @param validator Validator
	 * @param businessAccountRepo BusinessAccountRepository
	 * @param userAccountAssocRepo UserBusinessAccountAssocRepository
	 * @param accountAssocsService BusinessAccountAssocsService
	 */
	@Autowired
	public AccountService(
			AccountRepository repo,
			Validator validator,
			AccountRepository businessAccountRepo,
			UserAccountAssocRepository userAccountAssocRepo,
			AccountAssocsService accountAssocsService
	) {
		super(repo);
		this.validator = validator;
		this.businessAccountRepo = businessAccountRepo;
		this.userAccountAssocRepo = userAccountAssocRepo;
		this.accountAssocsService = accountAssocsService;
	}

	/**
	 *
	 * @param filters Search filters
	 * @param page Current page
	 * @param size Page size
	 * @return The search result
	 */
	public Page<AccountTeaserDto> search(Filters filters, Integer page, Integer size) {
		Sort sort = Sort.by(Sort.Direction.DESC, "insertedAt");
		Pageable pageable = PageRequest.of(page, size, sort);

		Specification<Account> specs = Specification.where(BaseModelSpecs.isActive());
		if ( filters != null ) {
			if ( !ListUtils.isEmpty(filters.getTypes()) ) {
				specs = specs.and(SearchAccountSpecs.hasTypes(filters.getTypes()));
			}
			if ( !ListUtils.isEmpty(filters.getLanguages()) ) {
				specs = specs.and(SearchAccountSpecs.speaks(filters.getLanguages()));
			}
			if ( !ListUtils.isEmpty(filters.getWorkingAreas()) ) {
				specs = specs.and(SearchAccountSpecs.worksIn(filters.getWorkingAreas()));
			}
			if ( filters.getDays() != null ) {
				specs = specs.and(SearchAccountSpecs.daysRange(filters.getDays()));
			}
			if ( filters.getDate() != null ) {
				LocalDate start = filters.getDate();
				LocalDate stop = start.plusDays(filters.getDays() - 1L);
				specs = specs.and(SearchAccountSpecs.available(DateUtils.getDateRange(start, stop)));
			}
		}

		return getRepo()
				.findAll(specs, pageable)
				.map(TransformAccount::toAccountTeaser);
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
				.and(SearchAccountSpecs.available(days));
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
		UserAccountAssoc assoc = userAccountAssocRepo.findByUserId(id);
		if ( assoc == null ) return null;
		return assoc.getAccount();
	}

	/**
	 *
	 * @param id
	 * @return
	 */
	public Account getByUser(Long id) {
		UserAccountAssoc assoc = userAccountAssocRepo.findByUserId(id);
		return assoc != null
				? assoc.getAccount()
				: null;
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
	 *
	 * @param account
	 */
	public void validateAndUpdateStatus(Account account) {

		// Find user for account
		UserAccountAssoc assoc = userAccountAssocRepo.findByAccountId(account.getId());
		User user = assoc.getUser();

		// Transform entity to dto
		AccountDto dto = TransformAccount.toDto(account);
		dto.setFirstName(user.getUserDetails().getFirstName());
		dto.setLastName(user.getUserDetails().getLastName());

		// If no validation errors set status to ACTIVE
		Set<ConstraintViolation<AccountDto>> errors = validator.validate(
				dto,
				AccountBasicsValidation.class,
				AccountPhotosValidation.class,
				AccountLicenceValidation.class,
				AccountCharacteristicsValidation.class);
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
	 *
	 * @param accountId The account to be deleted
	 */
	public void deleteAccount(Long accountId) {
		accountAssocsService.deleteAssociations(accountId);
		userAccountAssocRepo.deleteAllByAccountId(accountId);
		businessAccountRepo.markDeleted(accountId);
	}
}
