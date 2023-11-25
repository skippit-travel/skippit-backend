package com.tnt.skipper.service.listing;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tnt.skipper.dto.area.AreaGroupDto;
import com.tnt.skipper.dto.business.profile.CrewListingTeaserDto;
import com.tnt.skipper.dto.business.profile.PhoneDto;
import com.tnt.skipper.dto.business.profile.ProfileCreateDto;
import com.tnt.skipper.dto.file.MediaMetadata;
import com.tnt.skipper.dto.general.TagDto;
import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.model.account.assoc.AccountQualificationAssoc;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.file.SkippitFile;
import com.tnt.skipper.model.file.UploadType;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.repository.account.assoc.UserAccountAssocRepository;
import com.tnt.skipper.service.account.AccountService;
import com.tnt.skipper.service.file.UploadFacade;
import com.tnt.skipper.service.register.RegisterService;
import com.tnt.skipper.service.user.UserFacade;
import com.tnt.skipper.transform.TransformAreaGroup;
import com.tnt.skipper.transform.TransformPhone;
import com.tnt.skipper.transform.TransformProfile;
import com.tnt.skipper.transform.TransformQualification;
import com.tnt.skipper.transform.general.TransformTag;
import com.tnt.skipper.utils.ListUtils;
import com.tnt.skipper.validation.account.*;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author TnT
 */
@Service(CrewListingFacade.SPRING_KEY)
public class CrewListingFacade {
	public static final String SPRING_KEY = "com.tnt.skipper.service.listing.CrewListingFacade";
	private final Logger logger = LoggerFactory.getLogger(CrewListingFacade.class);

	private final Validator validator;
    private final UserFacade userFacade;
    private final UploadFacade uploadFacade;
	private final AccountService accountService;
	private final RegisterService registerService;
	private final UserAccountAssocRepository userAccountAssocRepository;

	/**
	 * Constructor
	 *
	 * @param validator Validator
     * @param uploadFacade UploadFacade
	 * @param accountService BusinessAccountService
	 * @param registerService registerService
	 * @param userAccountAssocRepository UserAccountAssocRepository
	 */
	@Autowired
	public CrewListingFacade(
			Validator validator,
            UserFacade userFacade,
            UploadFacade uploadFacade,
			AccountService accountService,
			RegisterService registerService,
			UserAccountAssocRepository userAccountAssocRepository
	) {
		this.validator = validator;
        this.userFacade = userFacade;
        this.uploadFacade = uploadFacade;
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
     * Get a crew listing teaser
     *
     * @param userId User id
     * @return CrewListingTeaserDto
     */
    public CrewListingTeaserDto getTeaser(Long userId) {
        Account account = accountService.getByUser(userId);
        return TransformProfile.toListingTeaserDto(account);
    }

	/**
	 *
	 * @param userId Logged in user
	 * @param dto Business profile values to save
	 * @return The updated business profile
	 */
	public Account saveDraft(Long userId, ProfileCreateDto dto) {

		// Get the account from database
		var userAccountAssoc = userAccountAssocRepository.findByUserId(userId);
		Account accountOld = userAccountAssoc != null
				? userAccountAssoc.getAccount()
				: registerService.createAccountForUser(userId);

		if (!Status.DRAFT.equals(accountOld.getStatus())) {
			return null;
		}

        // Update name
        userFacade.updateName(userId, dto.getFirstName(), dto.getLastName());

		// Copy values from dto to account
		var account = TransformProfile.copyFromDto(dto, accountOld);
		account = accountService.save(account);
		logger.info("Update account with id: {}", account.getId());

		return account;
	}

	/**
	 *
	 * @param userId Logged in user
	 * @param dto Business profile values to save
	 * @return The updated business profile
	 */
	public Set<ConstraintViolation<ProfileCreateDto>> submitForReview(Long userId, ProfileCreateDto dto) {

		Account account = saveDraft(userId, dto);
		Set<ConstraintViolation<ProfileCreateDto>> errors = validator.validate(dto,
                CrewListingTypeValidation.class,
                CrewListingPersonalValidation.class,
                CrewListingProfileValidation.class,
                CrewListingLicenceValidation.class
		);

		if (ListUtils.isEmpty(errors)) {
			account.setStatus(Status.PENDING);
			accountService.save(account);
		}

		return errors;
	}

    public Set<AccountQualificationAssoc> addQualification(
            Long userId,
            MultipartFile file,
            String meta,
            Long qualification,
            String other
    ) throws IOException {

        // Get the account from database
        var userAccountAssoc = userAccountAssocRepository.findByUserId(userId);
        Account accountOld = userAccountAssoc != null
                ? userAccountAssoc.getAccount()
                : registerService.createAccountForUser(userId);

        if (!Status.DRAFT.equals(accountOld.getStatus())) {
            return Collections.emptySet();
        }

        ObjectMapper mapper = new ObjectMapper();
        MediaMetadata mediaMeta = mapper.readValue(meta, MediaMetadata.class);

        // Upload the qualification photo
        SkippitFile skippitFile = uploadFacade.upload(userId, UploadType.QUALIFICATION, file, mediaMeta);

        // Associate photo with account
        accountOld.getQualifications()
            .add(
                AccountQualificationAssoc.builder()
                    .account(accountOld)
                    .qualification(TransformQualification.get(qualification))
                    .other(other)
                    .photo(skippitFile)
                    .build()
            );
        accountOld = accountService.save(accountOld);

        return accountOld.getQualifications();
    }

    public void deleteQualification(Long userId, Long id) {

        // Get the account from database
        var userAccountAssoc = userAccountAssocRepository.findByUserId(userId);
        if (userAccountAssoc == null) return;

        Account account = userAccountAssoc.getAccount();
        if (!Status.DRAFT.equals(account.getStatus())) return;

        account.setQualifications(
            account.getQualifications()
                .stream()
                .filter(qualification -> !qualification.getId().equals(id))
                .collect(Collectors.toSet())
        );
        accountService.save(account);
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

		account.setBio(
            Optional.ofNullable(bio)
                .map(String::trim)
                .orElse(null)
        );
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
				.map(ag -> TransformAreaGroup.fromDto(ag, true))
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
