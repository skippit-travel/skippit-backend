package com.tnt.skipper.service.listing;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.tnt.skipper.dto.area.AreaGroupDto;
import com.tnt.skipper.dto.file.MediaMetadata;
import com.tnt.skipper.dto.general.TagDto;
import com.tnt.skipper.dto.product.crew.CrewListingDto;
import com.tnt.skipper.dto.product.crew.CrewListingTeaserDto;
import com.tnt.skipper.dto.product.crew.PhoneDto;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.file.SkippitFile;
import com.tnt.skipper.model.file.UploadType;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.product.crew.Crew;
import com.tnt.skipper.model.product.crew.CrewStep;
import com.tnt.skipper.model.product.crew.assoc.CrewQualificationAssoc;
import com.tnt.skipper.model.product.crew.assoc.UserCrewAssoc;
import com.tnt.skipper.model.settings.CompanyDetails;
import com.tnt.skipper.repository.product.crew.assoc.UserCrewAssocRepository;
import com.tnt.skipper.service.file.UploadFacade;
import com.tnt.skipper.service.product.crew.CrewService;
import com.tnt.skipper.service.register.RegisterService;
import com.tnt.skipper.service.settings.CompanyDetailsService;
import com.tnt.skipper.service.user.UserFacade;
import com.tnt.skipper.transform.area.TransformAreaGroup;
import com.tnt.skipper.transform.TransformPhone;
import com.tnt.skipper.transform.general.TransformTag;
import com.tnt.skipper.transform.product.crew.TransformCrew;
import com.tnt.skipper.transform.product.crew.TransformQualification;
import com.tnt.skipper.transform.settings.TransformCompanyDetails;
import com.tnt.skipper.validation.product.crew.*;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
	private final CrewService crewService;
	private final RegisterService registerService;
    private final CompanyDetailsService companyDetailsService;
	private final UserCrewAssocRepository userCrewAssocRepository;

	/**
	 * Constructor
	 *
	 * @param validator Validator
	 * @param crewService CrewService
     * @param uploadFacade UploadFacade
	 * @param registerService RegisterService
     * @param companyDetailsService CompanyDetailsService
	 * @param userCrewAssocRepository UserCrewAssocRepository
	 */
	@Autowired
	public CrewListingFacade(
			Validator validator,
            UserFacade userFacade,
			CrewService crewService,
            UploadFacade uploadFacade,
			RegisterService registerService,
            CompanyDetailsService companyDetailsService,
			UserCrewAssocRepository userCrewAssocRepository
	) {
		this.validator = validator;
        this.userFacade = userFacade;
		this.crewService = crewService;
        this.uploadFacade = uploadFacade;
		this.registerService = registerService;
        this.companyDetailsService = companyDetailsService;
		this.userCrewAssocRepository = userCrewAssocRepository;
	}

	/**
	 *
	 * @param userId The id of crew to get
	 * @return The CrewListingDto fetched
	 */
	public Crew get(Long userId) {
        return Optional
                .ofNullable(crewService.findByUser(userId))
                .orElse(TransformCrew.getNew(userFacade.getUser(userId)));
	}

    /**
     * Get all crew listings
     *
     * @param userId Long
     * @return List<CrewListingTeaserDto>
     */
    public Page<CrewListingTeaserDto> getListings(Long userId, Pageable pageable) {
        return crewService.findAllByUser(userId, pageable)
                .map(TransformCrew::toListingTeaserDto);
    }

    /**
     * Get a crew listing teaser
     *
     * @param userId User id
     * @return CrewListingTeaserDto
     */
    public CrewListingTeaserDto getTeaser(Long userId) {
        Crew crew = crewService.findByUser(userId);
        return TransformCrew.toListingTeaserDto(crew);
    }

    /**
     * Validate the crew listing dto
     *
     * @param dto CrewListingDto
     * @return ObjectNode
     */
    public ObjectNode validate(CrewListingDto dto) {
        if (dto == null) return null;

        ObjectMapper mapper = new ObjectMapper();
        var types = mapper.createObjectNode();
        var step1 = mapper.createObjectNode();
        var step2 = mapper.createObjectNode();
        var step3 = mapper.createObjectNode();
        var step4 = mapper.createObjectNode();

        if (
                CrewStep.STEP_1.equals(dto.getStep()) ||
                CrewStep.STEP_2.equals(dto.getStep()) ||
                CrewStep.STEP_3.equals(dto.getStep()) ||
                CrewStep.STEP_4.equals(dto.getStep())
        ) {
            validator.validate(dto, CrewCreateTypeValidation.class)
                .forEach(violation -> types.putPOJO(violation.getPropertyPath().toString(), violation.getMessageTemplate()));
            validator.validate(dto, CrewCreateStep1Validation.class)
                .forEach(violation -> step1.putPOJO(violation.getPropertyPath().toString(), violation.getMessageTemplate()));
        }
        if (
                CrewStep.STEP_2.equals(dto.getStep()) ||
                CrewStep.STEP_3.equals(dto.getStep()) ||
                CrewStep.STEP_4.equals(dto.getStep())
        ) {
            validator.validate(dto, CrewCreateStep2Validation.class)
                .forEach(violation -> step2.putPOJO(violation.getPropertyPath().toString(), violation.getMessageTemplate()));
        }
        if (
                CrewStep.STEP_3.equals(dto.getStep()) ||
                CrewStep.STEP_4.equals(dto.getStep())
        ) {
            validator.validate(dto, CrewCreateStep3Validation.class)
                .forEach(violation -> step3.putPOJO(violation.getPropertyPath().toString(), violation.getMessageTemplate()));
        }
        if (
                CrewStep.STEP_4.equals(dto.getStep())
        ) {
            validator.validate(dto, CrewCreateStep4Validation.class)
                    .forEach(violation -> step4.putPOJO(violation.getPropertyPath().toString(), violation.getMessageTemplate()));
        }

        var errors = mapper.createObjectNode();
        if (!types.isEmpty()) errors.putPOJO("types", types);
        if (!step1.isEmpty()) errors.putPOJO(CrewStep.STEP_1.toString(), step1);
        if (!step2.isEmpty()) errors.putPOJO(CrewStep.STEP_2.toString(), step2);
        if (!step3.isEmpty()) errors.putPOJO(CrewStep.STEP_3.toString(), step3);
        if (!step4.isEmpty()) errors.putPOJO(CrewStep.STEP_4.toString(), step4);
        return errors;
    }

	/**
	 *
	 * @param userId Logged in user
	 * @param dto Crew values to save
	 * @return The updated crew
	 */
	public Crew saveDraft(Long userId, CrewListingDto dto) {

		// Get the crew from database
		var userCrewAssoc = userCrewAssocRepository.findByUserId(userId);
		Crew crewOld = userCrewAssoc != null
				? userCrewAssoc.getCrew()
				: registerService.createCrewForUser(userId);

		if (!Status.DRAFT.equals(crewOld.getStatus())) {
			return null;
		}

        // Update name
        userFacade.updateName(userId, dto.getFirstName(), dto.getLastName());

        // Save company details
        CompanyDetails company = null;
        if (dto.getCompany() != null) {
            CompanyDetails companyFromDB = dto.getCompany().getId() != null
                    ? companyDetailsService.findOne(dto.getCompany().getId())
                    : null;

            if (companyFromDB == null || Status.DRAFT.equals(companyFromDB.getStatus())) {
                // If company status is DRAFT, save company details here
                company = TransformCompanyDetails.fromDto(dto.getCompany(), crewOld.getUsers().stream().findFirst().orElse(null));
                company = companyDetailsService.save(company);
            }
            else if (Status.ACTIVE.equals(companyFromDB.getStatus())) {
                // If company status is ACTIVE, only connect with the already existing company
                company = TransformCompanyDetails.get(dto.getCompany().getId());
            }
        }

		// Copy values from dto to crew
		var crew = TransformCrew.copyFromDto(dto, crewOld, company);
		crew = crewService.save(crew);
		logger.info("Update crew with id: {}", crew.getId());

		return crew;
	}

    /**
     *
     * @param userId Logged in user
     * @param frontFile Front side identity card
     * @param frontMeta Front side identity card metadata
     * @param backFile Back side identity card
     * @param backMeta Back side identity card metadata
     * @return ObjectNode
     * @throws IOException Serialization or file write exception
     */
    public ObjectNode submitForReview(
            Long userId,
            MultipartFile frontFile,
            String frontMeta,
            MultipartFile backFile,
            String backMeta
    ) throws IOException {
        ObjectMapper mapper = new ObjectMapper();

        var userCrewAssoc = userCrewAssocRepository.findByUserId(userId);
        if (userCrewAssoc == null || !Status.DRAFT.equals(userCrewAssoc.getCrew().getStatus())) {
            return mapper.createObjectNode()
                    .put("status", "wrong state of status");
        }

        CrewListingDto values = TransformCrew.toListingDto(userCrewAssoc.getCrew());
        ObjectNode errors = validate(values);
        if (!errors.isEmpty()) return errors;

        MediaMetadata frontMediaMeta = mapper.readValue(frontMeta, MediaMetadata.class);
        MediaMetadata backMediaMeta = mapper.readValue(backMeta, MediaMetadata.class);

        // Upload the qualification photo
        SkippitFile frontSkippitFile = uploadFacade.upload(userId, UploadType.IDENTITY_CARD, frontFile, frontMediaMeta);
        SkippitFile backSkippitFile = uploadFacade.upload(userId, UploadType.IDENTITY_CARD, backFile, backMediaMeta);

        Crew crew = userCrewAssoc.getCrew();
        crew.setStatus(Status.PENDING);
        crew.getFiles().add(frontSkippitFile);
        crew.getFiles().add(backSkippitFile);
        crewService.save(crew);

        return errors;
    }

    public Set<CrewQualificationAssoc> addQualification(
            Long userId,
            MultipartFile file,
            String meta,
            Long qualification,
            String other
    ) throws IOException {

        // Get the crew from database
        var userCrewAssoc = userCrewAssocRepository.findByUserId(userId);
        Crew crewOld = userCrewAssoc != null
                ? userCrewAssoc.getCrew()
                : registerService.createCrewForUser(userId);

        if (!Status.DRAFT.equals(crewOld.getStatus())) {
            return Collections.emptySet();
        }

        ObjectMapper mapper = new ObjectMapper();
        MediaMetadata mediaMeta = mapper.readValue(meta, MediaMetadata.class);

        // Upload the qualification photo
        SkippitFile skippitFile = uploadFacade.upload(userId, UploadType.QUALIFICATION, file, mediaMeta);

        // Associate photo with crew
        crewOld.getQualifications()
            .add(
                CrewQualificationAssoc.builder()
                    .crew(crewOld)
                    .qualification(TransformQualification.get(qualification))
                    .other(other)
                    .photo(skippitFile)
                    .build()
            );
        crewOld = crewService.save(crewOld);

        return crewOld.getQualifications();
    }

    public void deleteQualification(Long userId, Long id) {

        // Get the crew from database
        var userCrewAssoc = userCrewAssocRepository.findByUserId(userId);
        if (userCrewAssoc == null) return;

        Crew crew = userCrewAssoc.getCrew();
        if (!Status.DRAFT.equals(crew.getStatus())) return;

        crew.setQualifications(
            crew.getQualifications()
                .stream()
                .filter(qualification -> !qualification.getId().equals(id))
                .collect(Collectors.toSet())
        );
        crewService.save(crew);
    }

    public void addCompany(Long crewId, CompanyDetails company) {
        Crew crew = crewService.findOne(crewId);
        crew.setStep(CrewStep.STEP_4);
        crew.setCompany(company);
        crewService.save(crew);
    }

    public boolean changeStatus(Long userId, Long crewId, Status status) {
        return userCrewAssocRepository.findByUserIdAndCrewId(userId, crewId)
            .map(UserCrewAssoc::getCrew)
            .map(crew -> {
                crew.setStatus(status);
                crewService.save(crew);
                return true;
            })
            .orElse(false);
    }

	/**
	 * Edit crew bio
	 *
	 * @param user User id
	 * @param bio New bio
	 */
	public void editBio(Long user, String bio) {
		var userCrewAssoc = userCrewAssocRepository.findByUserId(user);
		var crew = userCrewAssoc.getCrew();

		crew.setBio(
            Optional.ofNullable(bio)
                .map(String::trim)
                .orElse(null)
        );
		crewService.save(crew);
	}

	/**
	 * Edit languages
	 *
	 * @param user User id
	 * @param languages List of languages
	 */
	public void editLanguages(Long user, List<Language> languages) {
		var userCrewAssoc = userCrewAssocRepository.findByUserId(user);
		var crew = userCrewAssoc.getCrew();

		crew.setLanguages(new HashSet<>(languages));
		crewService.save(crew);
	}

	/**
	 * Edit working areas
	 *
	 * @param user User id
	 * @param areas List of area groups
	 */
	public void editAreas(Long user, List<AreaGroupDto> areas) {
		var userCrewAssoc = userCrewAssocRepository.findByUserId(user);
		var crew = userCrewAssoc.getCrew();

		crew.setAreaGroups(
			areas
				.stream()
				.map(ag -> TransformAreaGroup.fromDto(ag, true))
				.collect(Collectors.toSet())
		);
		crewService.save(crew);
	}

	/**
	 * Edit languages
	 *
	 * @param user User id
	 * @param tags List of tags
	 */
	public void editTags(Long user, List<TagDto> tags) {
		var userCrewAssoc = userCrewAssocRepository.findByUserId(user);
		var crew = userCrewAssoc.getCrew();

		crew.setTags(
				tags
				.stream()
				.map(TransformTag::fromDto)
				.collect(Collectors.toSet())
		);
		crewService.save(crew);
	}

	/**
	 * Edit phone
	 *
	 * @param user User id
	 * @param phone The new Phone
	 */
	public void editPhone(Long user, PhoneDto phone) {
		var userCrewAssoc = userCrewAssocRepository.findByUserId(user);
		var crew = userCrewAssoc.getCrew();

		crew.setPhone(TransformPhone.fromDto(phone));
		crewService.save(crew);
	}

	/**
	 * Edit date of birth
	 *
	 * @param user User id
	 * @param birth The new Date of birth
	 */
	public void editBirth(Long user, LocalDate birth) {
		var userCrewAssoc = userCrewAssocRepository.findByUserId(user);
		var crew = userCrewAssoc.getCrew();

		crew.setBirthday(birth);
		crewService.save(crew);
	}
}
