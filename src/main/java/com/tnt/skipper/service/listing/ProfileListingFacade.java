package com.tnt.skipper.service.listing;

import com.tnt.skipper.dto.area.AreaGroupDto;
import com.tnt.skipper.dto.business.profile.PhoneDto;
import com.tnt.skipper.dto.business.profile.ProfileCreateDto;
import com.tnt.skipper.dto.general.TagDto;
import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.model.area.AreaGroup;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.repository.account.assoc.UserAccountAssocRepository;
import com.tnt.skipper.service.account.AccountService;
import com.tnt.skipper.service.register.RegisterService;
import com.tnt.skipper.transform.TransformProfile;
import com.tnt.skipper.transform.TransformBase;
import com.tnt.skipper.transform.TransformPhone;
import com.tnt.skipper.transform.general.TransformTag;
import com.tnt.skipper.utils.ListUtils;
import com.tnt.skipper.validation.account.ProfileCreateBasicsValidation;
import com.tnt.skipper.validation.account.ProfileCreateDetailsValidation;
import com.tnt.skipper.validation.account.ProfileCreateLicenceValidation;
import com.tnt.skipper.validation.account.ProfileCreatePhotosValidation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.validation.ConstraintViolation;
import javax.validation.Validator;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author TnT
 */
@Service(ProfileListingFacade.SPRING_KEY)
public class ProfileListingFacade {
	public static final String SPRING_KEY = "com.tnt.skipper.service.listing.ProfileListingFacade";
	private final Logger logger = LoggerFactory.getLogger(ProfileListingFacade.class);

	private final Validator validator;
	private final AccountService accountService;
	private final RegisterService registerService;
	private final UserAccountAssocRepository userAccountAssocRepository;

	/**
	 * Constructor
	 *
	 * @param validator Validator
	 * @param accountService BusinessAccountService
	 * @param registerService registerService
	 * @param userAccountAssocRepository UserAccountAssocRepository
	 */
	@Autowired
	public ProfileListingFacade(
			Validator validator,
			AccountService accountService,
			RegisterService registerService,
			UserAccountAssocRepository userAccountAssocRepository
	) {
		this.validator = validator;
		this.accountService = accountService;
		this.registerService = registerService;
		this.userAccountAssocRepository = userAccountAssocRepository;
	}

	/**
	 *
	 * @param id The id of account to get
	 * @return The AccountDto fetched
	 */
	public ProfileCreateDto get(Long id) {
		Account account = accountService.getByUser(id);
		return TransformProfile.toCreateDto(account);
	}

	/**
	 *
	 * @param user Logged in user
	 * @param dto Business profile values to save
	 * @return The updated business profile
	 */
	public Account saveDraft(User user, ProfileCreateDto dto) {

		// Get the account from database
		var userAccountAssoc = userAccountAssocRepository.findByUserId(user.getId());
		Account accountOld = userAccountAssoc != null
				? userAccountAssoc.getAccount()
				: registerService.createAccountForUser(user);

		if (!Status.DRAFT.equals(accountOld.getStatus())) {
			return null;
		}

		// Copy values from dto to account
		var account = TransformProfile.copyFromDto(dto, accountOld);
		account = accountService.save(account);
		logger.info("Update account with id: {}", account.getId());

		return account;
	}

	/**
	 *
	 * @param user Logged in user
	 * @param dto Business profile values to save
	 * @return The updated business profile
	 */
	public Set<ConstraintViolation<ProfileCreateDto>> submitForReview(User user, ProfileCreateDto dto) {

		Account account = saveDraft(user, dto);
		Set<ConstraintViolation<ProfileCreateDto>> errors = validator.validate(dto,
				ProfileCreateLicenceValidation.class,
				ProfileCreateBasicsValidation.class,
				ProfileCreateDetailsValidation.class,
				ProfileCreatePhotosValidation.class
		);

		if (ListUtils.isEmpty(errors)) {
			account.setStatus(Status.PENDING);
			accountService.save(account);
		}

		return errors;
	}

	/**
	 * Edit account bio
	 *
	 * @param user User id
	 * @param bio New bio
	 */
	public void editBio(Long user, String bio) {
		var userAccountAssoc = userAccountAssocRepository.findByUserId(user);
		var account = userAccountAssoc.getAccount();

		account.setBio(StringUtils.trimWhitespace(bio));
		accountService.save(account);
	}

	/**
	 * Edit languages
	 *
	 * @param user User id
	 * @param languages List of languages
	 */
	public void editLanguages(Long user, List<Language> languages) {
		var userAccountAssoc = userAccountAssocRepository.findByUserId(user);
		var account = userAccountAssoc.getAccount();

		account.setLanguages(new HashSet<>(languages));
		accountService.save(account);
	}

	/**
	 * Edit working areas
	 *
	 * @param user User id
	 * @param areas List of area groups
	 */
	public void editAreas(Long user, List<AreaGroupDto> areas) {
		var userAccountAssoc = userAccountAssocRepository.findByUserId(user);
		var account = userAccountAssoc.getAccount();

		account.setAreaGroups(
			areas
				.stream()
				.map(ag -> TransformBase.fromDto(new AreaGroup(), ag))
				.collect(Collectors.toSet())
		);
		accountService.save(account);
	}

	/**
	 * Edit languages
	 *
	 * @param user User id
	 * @param tags List of tags
	 */
	public void editTags(Long user, List<TagDto> tags) {
		var userAccountAssoc = userAccountAssocRepository.findByUserId(user);
		var account = userAccountAssoc.getAccount();

		account.setTags(
				tags
				.stream()
				.map(TransformTag::fromDto)
				.collect(Collectors.toSet())
		);
		accountService.save(account);
	}

	/**
	 * Edit phone
	 *
	 * @param user User id
	 * @param phone The new Phone
	 */
	public void editPhone(Long user, PhoneDto phone) {
		var userAccountAssoc = userAccountAssocRepository.findByUserId(user);
		var account = userAccountAssoc.getAccount();

		account.setPhone(TransformPhone.fromDto(phone));
		accountService.save(account);
	}

	/**
	 * Edit date of birth
	 *
	 * @param user User id
	 * @param birth The new Date of birth
	 */
	public void editBirth(Long user, LocalDate birth) {
		var userAccountAssoc = userAccountAssocRepository.findByUserId(user);
		var account = userAccountAssoc.getAccount();

		account.setBirthday(birth);
		accountService.save(account);
	}
}
