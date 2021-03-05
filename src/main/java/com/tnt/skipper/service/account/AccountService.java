package com.tnt.skipper.service.account;

import com.tnt.skipper.dto.account.business.AccountDto;
import com.tnt.skipper.dto.account.business.AccountTeaserDto;
import com.tnt.skipper.dto.filters.PageFilters;
import com.tnt.skipper.dto.filters.SearchFilters;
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
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import javax.validation.ConstraintViolation;
import javax.validation.Validator;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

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
	 * Search profile listings
	 *
	 * @param searchFilters Search filters
	 * @param pageFilters Page filters
	 * @return The search result
	 */
	public Page<AccountTeaserDto> search(SearchFilters searchFilters, PageFilters pageFilters, @Nullable String[] sort) {

		List<Sort.Order> orders = Arrays.stream(Optional.ofNullable(sort).orElse(new String[] {}))
				.map(_sort -> _sort.split(":"))
				.map(_sort -> new Sort.Order(Sort.Direction.valueOf(_sort[1]), _sort[0]))
				.collect(Collectors.toList());

		Pageable pageable = PageRequest.of(pageFilters.getPage(), pageFilters.getSize(), Sort.by(orders));

		List<LocalDate> days = DateUtils.getDaysRangeExclusive(
				searchFilters.getFrom(),
				Optional.ofNullable(searchFilters.getTo())
						.map(to -> to.minusDays(1))
						.orElse(null)
		);
		Specification<Account> specs = Specification.where(BaseModelSpecs.isActive());
		if ( !ListUtils.isEmpty(searchFilters.getTypes()) ) {
			specs = specs.and(SearchAccountSpecs.hasTypes(searchFilters.getTypes()));
		}
		if ( searchFilters.getLicenceType() != null ) {
			specs = specs.and(SearchAccountSpecs.hasLicenceTypes(searchFilters.getLicenceType()));
		}
		if ( !ListUtils.isEmpty(searchFilters.getLanguages()) ) {
			specs = specs.and(SearchAccountSpecs.speaks(searchFilters.getLanguages()));
		}
		if ( !ListUtils.isEmpty(searchFilters.getLocation()) ) {
			specs = specs.and(SearchAccountSpecs.worksIn(searchFilters.getLocation()));
		}
		if ( !days.isEmpty() ) {
			specs = specs
					.and(SearchAccountSpecs.daysRange(days.size()))
					.and(SearchAccountSpecs.available(days));
		}

		return getRepo()
				.findAll(specs, pageable)
				.map(account -> TransformAccount.toAccountTeaser(account, days));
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
