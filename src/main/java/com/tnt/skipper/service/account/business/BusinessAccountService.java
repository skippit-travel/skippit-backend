package com.tnt.skipper.service.account.business;

import com.tnt.skipper.dto.account.business.BusinessAccountDto;
import com.tnt.skipper.dto.account.business.EditBusinessAccountDto;
import com.tnt.skipper.dto.search.Filters;
import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.account.business.assoc.UserBusinessAccountAssoc;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.model.user.UserDetails;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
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
	public Page<EditBusinessAccountDto> search(Filters filters, Integer page, Integer size) {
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
				specs = specs.and(SearchBusinessAccountSpecs.available(filters.getDate()));
			}
		}

		Page<BusinessAccount> baPage = getRepo().findAll(specs, pageable);
		List<Long> ids = baPage.getContent().stream().map(ba -> ba.getId()).collect(Collectors.toList());
		List<UserBusinessAccountAssoc> userAssocs = userAccountAssocRepo.findAllByAccountIdIn(ids);

		return baPage
				.map(TransformBusinessAccount::toEditDtoMin)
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
	public EditBusinessAccountDto getEditDtoByUser(Long id) {
		EditBusinessAccountDto dto = new EditBusinessAccountDto();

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
	 * Create new BusinessAccount with associations
	 *
	 * @param user
	 * @param dto
	 * @return
	 */
	public BusinessAccount createAccount(User user, EditBusinessAccountDto dto) {

		// Save new BusinessAccount
		BusinessAccount account = save(TransformBusinessAccount.fromEditDto(dto));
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
	public void updateAccount(EditBusinessAccountDto dto) {

		// Save first and last name to UserDetails
		UserBusinessAccountAssoc assoc = userAccountAssocRepo.findByAccountId(dto.getId());
		User user = assoc.getUser();
		UserDetails userDetails = user.getUserDetails();
		if ( userDetails == null ) {
			userDetails = new UserDetails();
		}
		userDetails.setFirstName(dto.getFirstName());
		userDetails.setLastName(dto.getLastName());
		userDetails = userDetailsRepo.save(userDetails);

		user.setUserDetails(userDetails);
		userRepo.save(user);

		// Get the account by id and copy values from dto
		BusinessAccount account = TransformBusinessAccount.fromEditDto(dto);
		save(account);

		// Update Associations
		businessAccountAssocsService.updateAssociations(account, dto);
	}

	/**
	 * Update account values and associations
	 *
	 * @param dto
	 */
	public void updateBasics(User user, EditBusinessAccountDto dto) {

		// Save first and last name to UserDetails
		// TODO: Decide wether we want first and last name in profile steps
//		UserDetails userDetails = user.getUserDetails();
//		if ( userDetails == null ) {
//			userDetails = new UserDetails();
//		}
//		userDetails.setFirstName(dto.getFirstName());
//		userDetails.setLastName(dto.getLastName());
//		userDetailsRepo.save(userDetails);

		// Get the account by id and copy values from dto
		BusinessAccount account = TransformBusinessAccount.fromEditDto(dto);
		account = save(account);
		logger.info("Update skipper account with id: " + account.getId());

		// If account id null create associate new account with user
		if ( dto.getId() == null ) {
			// Save new User - Skipper association
			UserBusinessAccountAssoc ubaAssoc = new UserBusinessAccountAssoc(user, account);
			userAccountAssocRepo.save(ubaAssoc);
			logger.info("Created association between user: " + user.getId() + " and skipper account: " + account.getId() + " with assoc id: " + ubaAssoc.getId());
		}
	}

	/**
	 * Update Characteristics
	 *
	 * @param dto
	 */
	public void updateCharacteristics(EditBusinessAccountDto dto) {
		BusinessAccount account = TransformBusinessAccount.fromEditDto(dto);
		businessAccountAssocsService.updateTypeAssociations(account, dto.getTypes());
		businessAccountAssocsService.updateLanguageAssociations(account, dto.getLanguages());
		businessAccountAssocsService.updateWorkingAreaAssociations(account, dto.getWorkingAreas());
	}

	/**
	 * Update Licence
	 *
	 * @param dto
	 */
	public void updateLicence(EditBusinessAccountDto dto) {
		BusinessAccount account = TransformBusinessAccount.fromEditDto(dto);
		businessAccountAssocsService.updateLicenceAssociations(account, dto.getLicences());
	}

	/**
	 * Update Character
	 *
	 * @param dto
	 */
	public void updateCharacter(EditBusinessAccountDto dto) {
		BusinessAccount account = TransformBusinessAccount.fromEditDto(dto);
		businessAccountAssocsService.updateCharactersAssociations(account, dto.getCharacters());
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
