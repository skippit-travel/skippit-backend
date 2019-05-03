package com.tnt.skipper.service.account.business;

import com.tnt.skipper.dto.account.business.BusinessAccountDto;
import com.tnt.skipper.dto.search.Filters;
import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.account.business.assoc.UserBusinessAccountAssoc;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.repository.account.business.BusinessAccountRepository;
import com.tnt.skipper.repository.account.business.assoc.UserBusinessAccountAssocRepository;
import com.tnt.skipper.repository.user.UserDetailsRepository;
import com.tnt.skipper.repository.user.UserRepository;
import com.tnt.skipper.service.AbstractService;
import com.tnt.skipper.service.account.business.assoc.BusinessAccountAssocsService;
import com.tnt.skipper.specifications.base.BaseModelSpecs;
import com.tnt.skipper.specifications.search.account.business.SearchBusinessAccountSpecs;
import com.tnt.skipper.transform.TransformBusinessAccount;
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
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
@Service(BusinessAccountService.SPRING_KEY)
public class BusinessAccountService extends AbstractService<BusinessAccount, BusinessAccountRepository> {
	public static final String SPRING_KEY = "com.tnt.skipper.service.account.business.BusinessAccountService";

	private Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private Validator validator;

	private UserRepository userRepo;
	private UserDetailsRepository userDetailsRepo;
	private BusinessAccountRepository businessAccountRepo;
	private UserBusinessAccountAssocRepository userAccountAssocRepo;
	private BusinessAccountAssocsService businessAccountAssocsService;


	/**
	 * Constructor
	 *
	 * @param repo
	 * @param userRepo
	 * @param userDetailsRepo
	 * @param businessAccountRepo
	 * @param userAccountAssocRepo
	 * @param businessAccountAssocsService
	 */
	@Autowired
	public BusinessAccountService(
			BusinessAccountRepository repo,
			UserRepository userRepo,
			UserDetailsRepository userDetailsRepo,
			BusinessAccountRepository businessAccountRepo,
			UserBusinessAccountAssocRepository userAccountAssocRepo,
			BusinessAccountAssocsService businessAccountAssocsService) {
		super(repo);
		this.userRepo = userRepo;
		this.userDetailsRepo = userDetailsRepo;
		this.businessAccountRepo = businessAccountRepo;
		this.userAccountAssocRepo = userAccountAssocRepo;
		this.businessAccountAssocsService = businessAccountAssocsService;
	}

	/**
	 *
	 * @param page
	 * @param size
	 * @return
	 */
	public Page<BusinessAccountDto> search(Filters filters, Integer page, Integer size) {
		Sort sort = Sort.by(Sort.Direction.DESC, "insertedAt");
		Pageable pageable = PageRequest.of(page, size, sort);

//		Page<Object[]> idsPage = getRepo().searchIds(pageable, Arrays.asList(BusinessAccountType.SKIPPER));
//		List<Long> ids = idsPage.getContent().stream().map(o -> Long.valueOf(o[0].toString())).collect(Collectors.toList());
//		List<BusinessAccount> accounts = getRepo().findAllByIdIn(ids);
//		List<UserBusinessAccountAssoc> userAssocs = userAccountAssocRepo.findAllByAccountIdIn(ids);
//
//		return idsPage
//				.map(idPage -> idPage[0])
//				.map(id -> accounts.stream().filter(a -> id.equals(a.getId())).findFirst().get())
//				.map(BusinessAccount::toDtoMin)
//				.map(dto -> {
//					Optional<UserBusinessAccountAssoc> assoc = userAssocs
//							.stream()
//							.filter(ua -> dto.getId().equals(ua.getAccount().getId()))
//							.findFirst();
//					if ( assoc.isPresent() && assoc.get().getUser().getUserDetails()!= null ) {
//						dto.setFirstName(assoc.get().getUser().getUserDetails().getFirstName());
//						dto.setLastName(assoc.get().getUser().getUserDetails().getLastName());
//					}
//					return dto;
//				});

		Specification<BusinessAccount> specs = Specification.where(BaseModelSpecs.isActive());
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
			if ( filters.getDate() != null ) {
				specs = specs.and(SearchBusinessAccountSpecs.available(filters.getDate(), filters.getDays()));
			}
		}

		Page<BusinessAccount> baPage = getRepo().findAll(specs, pageable);
		List<Long> ids = baPage.getContent().stream().map(ba -> ba.getId()).collect(Collectors.toList());
		List<UserBusinessAccountAssoc> userAssocs = userAccountAssocRepo.findAllByAccountIdIn(ids);

		return baPage
				.map(TransformBusinessAccount::toDtoMin)
				.map(dto -> {
					Optional<UserBusinessAccountAssoc> assoc = userAssocs
							.stream()
							.filter(ua -> dto.getId().equals(ua.getAccount().getId()))
							.findFirst();
					if ( assoc.isPresent() && assoc.get().getUser().getUserDetails()!= null ) {
						dto.setFirstName(assoc.get().getUser().getUserDetails().getFirstName());
						dto.setLastName(assoc.get().getUser().getUserDetails().getLastName());
					}
					return dto;
				});
	}

	/**
	 *
	 * @param id
	 * @return
	 */
	public BusinessAccountDto getDtoById(Long id) {
		UserBusinessAccountAssoc assoc = userAccountAssocRepo.findByAccountId(id);
		BusinessAccount account = findOne(id);
		BusinessAccountDto dto = TransformBusinessAccount.toDtoPublic(account);
		if ( assoc != null && assoc.getUser() != null && assoc.getUser().getUserDetails() != null ) {
			dto.setFirstName(assoc.getUser().getUserDetails().getFirstName());
			dto.setLastName(assoc.getUser().getUserDetails().getLastName());
		}
		return dto;
	}

	/**
	 *
	 * @param id
	 * @return
	 */
	public BusinessAccount findByUser(Long id) {
		UserBusinessAccountAssoc assoc = userAccountAssocRepo.findByUserId(id);
		if ( assoc == null ) return null;
		return assoc.getAccount();
	}

	/**
	 *
	 * @param id
	 * @return
	 */
	public BusinessAccountDto getEditDtoByUser(Long id) {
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
	 * @param dto
	 */
	public BusinessAccount updateBasics(User user, BusinessAccountDto dto) {

		// Get the account from database
		BusinessAccount account = findOne(dto.getId());

		// Copy basics and save
		TransformBusinessAccount.copyBasics(dto, account);
		account = save(account);
		logger.info("Update skipper account with id: " + account.getId());

		// If account id null associate new account with user
		if ( dto.getId() == null ) {
			// Save new User - Skipper association
			UserBusinessAccountAssoc ubaAssoc = new UserBusinessAccountAssoc(user, account);
			userAccountAssocRepo.save(ubaAssoc);
			logger.info("Created association between user: " + user.getId() + " and skipper account: " + account.getId() + " with assoc id: " + ubaAssoc.getId());
		}

		return account;
	}

	/**
	 * Update Characteristics
	 *
	 * @param dto
	 */
	public void updateCharacteristics(BusinessAccountDto dto) {
		BusinessAccount account = TransformBusinessAccount.fromDto(dto);
		businessAccountAssocsService.updateTypeAssociations(account, dto.getTypes());
		businessAccountAssocsService.updateLanguageAssociations(account, dto.getLanguages());
		businessAccountAssocsService.updateWorkingAreaAssociations(account, dto.getWorkingAreas());
	}

	/**
	 * Update Licence
	 *
	 * @param dto
	 */
	public void updateLicence(BusinessAccountDto dto) {
		BusinessAccount account = TransformBusinessAccount.fromDto(dto);
		businessAccountAssocsService.updateLicenceAssociations(account, dto.getLicences());
	}

	/**
	 * Update Character
	 *
	 * @param dto
	 */
	public void updateCharacter(BusinessAccountDto dto) {
		BusinessAccount account = TransformBusinessAccount.fromDto(dto);
		businessAccountAssocsService.updateCharactersAssociations(account, dto.getCharacters());
	}

	/**
	 *
	 * @param account
	 */
	public void validateAndUpdateStatus(BusinessAccount account) {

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
