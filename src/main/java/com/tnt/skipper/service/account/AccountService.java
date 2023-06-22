package com.tnt.skipper.service.account;

import com.tnt.skipper.security.model.AuthUser;
import com.tnt.skipper.dto.business.profile.ProfileTeaserDto;
import com.tnt.skipper.dto.filters.PageFilters;
import com.tnt.skipper.dto.filters.SearchFilters;
import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.model.account.assoc.UserAccountAssoc;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.repository.account.AccountRepository;
import com.tnt.skipper.repository.account.assoc.UserAccountAssocRepository;
import com.tnt.skipper.service.AbstractService;
import com.tnt.skipper.service.account.assoc.AccountAssocsService;
import com.tnt.skipper.specifications.base.BaseModelSpecs;
import com.tnt.skipper.specifications.search.SearchAccountSpecs;
import com.tnt.skipper.transform.TransformProfile;
import com.tnt.skipper.utils.DateUtils;
import com.tnt.skipper.utils.ListUtils;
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

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author TnT
 */
@Service(AccountService.SPRING_KEY)
public class AccountService extends AbstractService<Account, AccountRepository> {
	public static final String SPRING_KEY = "com.tnt.skipper.service.account.business.AccountService";
	private final Logger logger = LoggerFactory.getLogger(AccountService.class);

	private final AccountRepository businessAccountRepo;
	private final AccountAssocsService accountAssocsService;
	private final UserAccountAssocRepository userAccountAssocRepo;


	/**
	 * Constructor
	 *
	 * @param repo BusinessAccountRepository
	 * @param businessAccountRepo AccountRepository
	 * @param accountAssocsService AccountAssocsService
	 * @param userAccountAssocRepo UserAccountAssocRepository
	 */
	@Autowired
	public AccountService(
			AccountRepository repo,
			AccountRepository businessAccountRepo,
			AccountAssocsService accountAssocsService,
			UserAccountAssocRepository userAccountAssocRepo
	) {
		super(repo);
		this.businessAccountRepo = businessAccountRepo;
		this.accountAssocsService = accountAssocsService;
		this.userAccountAssocRepo = userAccountAssocRepo;
	}

	/**
	 * Search profile listings
	 *
	 * @param searchFilters Search filters
	 * @param pageFilters Page filters
	 * @return The search result
	 */
	public Page<ProfileTeaserDto> search(SearchFilters searchFilters, PageFilters pageFilters, @Nullable String[] sort) {

		List<Sort.Order> orders = Arrays.stream(Optional.ofNullable(sort).orElse(new String[] {}))
				.map(_sort -> _sort.split(":"))
				.map(_sort -> new Sort.Order(Sort.Direction.valueOf(_sort[1]), _sort[0]))
				.collect(Collectors.toList());

		Pageable pageable = PageRequest.of(pageFilters.getPage(), pageFilters.getSize(), Sort.by(orders));

		List<LocalDate> days = DateUtils.getDaysRangeStartInclusiveStopExclusive(searchFilters.getFrom(), searchFilters.getTo());
		Specification<Account> specs = Specification.where(BaseModelSpecs.isActive());
		if ( !ListUtils.isEmpty(searchFilters.getTypes()) ) {
			specs = specs.and(SearchAccountSpecs.hasTypes(searchFilters.getTypes()));
		}
		if ( !ListUtils.isEmpty(searchFilters.getLicenceTypes()) ) {
			specs = specs.and(SearchAccountSpecs.hasLicenceTypes(searchFilters.getLicenceTypes()));
		}
		if ( !ListUtils.isEmpty(searchFilters.getLanguages()) ) {
			specs = specs.and(SearchAccountSpecs.speaks(searchFilters.getLanguages()));
		}
		if ( !ListUtils.isEmpty(searchFilters.getLocations()) ) {
			specs = specs.and(SearchAccountSpecs.worksInArea(searchFilters.getLocations()));
		}
		if ( !days.isEmpty() ) {
			specs = specs
					.and(SearchAccountSpecs.validateMinMaxDays(days.size()))
					.and(SearchAccountSpecs.available(days));
		}

		return getRepo()
				.findAll(specs, pageable)
				.map(account -> TransformProfile.toAccountTeaser(account, days));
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
	public Account getAvailableAccountForDates(Long id, List<LocalDate> days) {

		Specification<Account> specs = Specification
				.where(BaseModelSpecs.<Account>isActive())
				.and(BaseModelSpecs.<Account>withId(id))
				.and(SearchAccountSpecs.available(days));
		Optional<Account> account = getRepo().findOne(specs);

		return account.orElse(null);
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
	 * @param user Logged in user
	 * @param profileId Profile id to check if {@param user} is the owner
	 * @return Is owner?
	 */
	public boolean isOwner(AuthUser user, Long profileId) {
		if ( user == null ) return false;
		UserAccountAssoc assoc = userAccountAssocRepo.findByUserId(user.getId());
		return (
				assoc != null &&
				assoc.getAccount().getId().equals(profileId)
		);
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
