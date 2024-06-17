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
import com.tnt.skipper.model.settings.CompanyDetails;
import com.tnt.skipper.service.file.UploadFacade;
import com.tnt.skipper.service.product.crew.CrewService;
import com.tnt.skipper.service.register.RegisterService;
import com.tnt.skipper.service.settings.CompanyDetailsService;
import com.tnt.skipper.service.user.UserFacade;
import com.tnt.skipper.transform.TransformPhone;
import com.tnt.skipper.transform.area.TransformAreaGroup;
import com.tnt.skipper.transform.general.TransformTag;
import com.tnt.skipper.transform.product.crew.TransformCrew;
import com.tnt.skipper.transform.product.crew.TransformQualification;
import com.tnt.skipper.transform.settings.TransformCompanyDetails;
import com.tnt.skipper.utils.ListUtils;
import com.tnt.skipper.validation.product.crew.*;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author TnT
 */
@Service(SkippersListingFacade.SPRING_KEY)
public class SkippersListingFacade {
	public static final String SPRING_KEY = "com.tnt.skipper.service.listing.SkippersListingFacade";
	private final Logger logger = LoggerFactory.getLogger(SkippersListingFacade.class);

	private final Validator validator;
    private final UserFacade userFacade;
	private final CrewService crewService;
    private final UploadFacade uploadFacade;
	private final RegisterService registerService;
    private final CompanyDetailsService companyDetailsService;

    /**
     * Constructor
     *
     * @param validator Validator
     * @param userFacade UserFacade
     * @param crewService CrewService
     * @param uploadFacade UploadFacade
     * @param registerService RegisterService
     * @param companyDetailsService CompanyDetailService
     */
	@Autowired
	public SkippersListingFacade(
			Validator validator,
            UserFacade userFacade,
			CrewService crewService,
            UploadFacade uploadFacade,
			RegisterService registerService,
            CompanyDetailsService companyDetailsService
	) {
		this.validator = validator;
        this.userFacade = userFacade;
		this.crewService = crewService;
        this.uploadFacade = uploadFacade;
		this.registerService = registerService;
        this.companyDetailsService = companyDetailsService;
	}

	/**
	 *
     * @param userId The id of crew to get
	 * @param crewId The id of the crew
	 * @return The CrewListingDto fetched
	 */
	public Crew get(Long userId, Long crewId) {
        return crewService.findByUserAndCrew(userId, crewId)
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
     * Create a new draft crew
     *
     * @param userId User id
     * @return Crew
     */
    public Crew createDraft(Long userId) {
        return registerService.createCrewForUser(userId);
    }

	/**
	 *
     * @param userId Logged in user
	 * @param crewId Crew id
	 * @param dto Crew values to save
	 * @return The updated crew
	 */
	public Crew saveDraft(Long userId, Long crewId, CrewListingDto dto) {

        // Get the crew from database
        var crewOld = crewService.findByUserAndCrew(userId, crewId)
                .orElseGet(() -> registerService.createCrewForUser(userId));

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
     * @param crewId Crew id
     * @param frontFile Front side identity card
     * @param frontMeta Front side identity card metadata
     * @param backFile Back side identity card
     * @param backMeta Back side identity card metadata
     * @return ObjectNode
     * @throws IOException Serialization or file write exception
     */
    public ObjectNode submitForReview(
            Long userId,
            Long crewId,
            MultipartFile frontFile,
            String frontMeta,
            MultipartFile backFile,
            String backMeta
    ) throws IOException {
        ObjectMapper mapper = new ObjectMapper();

        var crew = crewService.findByUserAndCrew(userId, crewId)
                .orElse(null);

        if (crew == null || !Status.DRAFT.equals(crew.getStatus())) {
            return mapper.createObjectNode()
                    .put("status", "wrong state of status");
        }

        CrewListingDto values = TransformCrew.toListingDto(crew);
        ObjectNode errors = validate(values);
        if (!errors.isEmpty()) return errors;

        MediaMetadata frontMediaMeta = mapper.readValue(frontMeta, MediaMetadata.class);
        MediaMetadata backMediaMeta = mapper.readValue(backMeta, MediaMetadata.class);

        // Upload the qualification photo
        SkippitFile frontSkippitFile = uploadFacade.upload(userId, UploadType.IDENTITY_CARD, frontFile, frontMediaMeta);
        SkippitFile backSkippitFile = uploadFacade.upload(userId, UploadType.IDENTITY_CARD, backFile, backMediaMeta);

        crew.setStatus(Status.PENDING);
        crew.getFiles().add(frontSkippitFile);
        crew.getFiles().add(backSkippitFile);
        crewService.save(crew);

        return errors;
    }

    /**
     * Adds a qualification to a crew.
     *
     * @param userId         The ID of the user.
     * @param crewId         The ID of the crew.
     * @param file           The qualification file.
     * @param meta           The metadata of the qualification file.
     * @param qualification The ID of the qualification.
     * @param other          Other information related to the qualification.
     * @return The set of CrewQualificationAssoc objects after adding the qualification.
     * @throws IOException If there is an error in file handling.
     */
    public Set<CrewQualificationAssoc> addQualification(
            Long userId,
            Long crewId,
            MultipartFile file,
            String meta,
            Long qualification,
            String other
    ) throws IOException {

        // Get the crew from database
        Crew crewOld = crewService.findByUserAndCrew(userId, crewId)
                .orElseGet(() -> registerService.createCrewForUser(userId));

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

    /**
     * Delete qualification from crew by id
     *
     * @param userId The id of the user
     * @param crewId The id of the crew
     * @param id The id of the qualification to delete
     */
    public void deleteQualification(Long userId, Long crewId, Long id) {

        // Get the crew from database
        var crew = crewService.findByUserAndCrew(userId, crewId)
                .orElse(null);

        if (crew == null || !Status.DRAFT.equals(crew.getStatus())) {
            return;
        }

        crew.setQualifications(
            crew.getQualifications()
                .stream()
                .filter(qualification -> !qualification.getId().equals(id))
                .collect(Collectors.toSet())
        );
        crewService.save(crew);
    }

    /**
     * Adds a CompanyDetails object to a Crew object.
     *
     * @param crewId  The ID of the crew.
     * @param company The CompanyDetails object to add.
     */
    public void addCompany(Long crewId, CompanyDetails company) {
        Crew crew = crewService.findOne(crewId);
        crew.setStep(CrewStep.STEP_4);
        crew.setCompany(company);
        crewService.save(crew);
    }

    /**
     * Changes the status of a crew for a specific user.
     *
     * @param userId The ID of the user.
     * @param crewId The ID of the crew.
     * @param status The new status for the crew.
     * @return true if the status was changed successfully, false otherwise.
     */
    public boolean changeStatus(Long userId, Long crewId, Status status) {
        return crewService.findByUserAndCrew(userId, crewId)
            .map(crew -> {
                crew.setStatus(status);
                crewService.save(crew);
                return true;
            })
            .orElse(false);
    }

    /**
     * Deletes the crew associated with the given userId and skipperId.
     * This method marks the crew as deleted in the database by updating the status field to "DELETED".
     *
     * @param userId    The ID of the user associated with the crew
     * @param skipperId The ID of the skipper to be deleted
     * @return true if the crew was successfully deleted, false otherwise
     */
    public boolean delete(Long userId, Long skipperId) {
        return crewService.deleteCrew(userId, skipperId) > 0;
    }

	/**
	 * Edit crew bio
	 *
	 * @param crewId Crew id
     * @param userId User id
	 * @param bio New bio
	 */
	public boolean editBio(Long crewId, Long userId, String bio) {
        if (!StringUtils.hasText(bio)) return false;
		return crewService.findByUserAndCrew(userId, crewId)
                .map(skipper -> {
                    skipper.setBio(bio.trim());
                    return crewService.save(skipper);
                })
                .isPresent();
	}

	/**
	 * Edit languages
	 *
	 * @param crewId Crew id
     * @param userId User id
	 * @param languages List of languages
	 */
	public boolean editLanguages(Long crewId, Long userId, List<Language> languages) {
        if (ListUtils.isEmpty(languages)) return false;
        return crewService.findByUserAndCrew(userId, crewId)
                .map(skipper -> {
                    skipper.setLanguages(new HashSet<>(languages));
                    return crewService.save(skipper);
                })
                .isPresent();
	}

	/**
	 * Edit working areas
	 *
     * @param crewId Crew id
	 * @param userId User id
	 * @param areas List of area groups
	 */
	public boolean editAreas(Long crewId, Long userId, List<AreaGroupDto> areas) {
        if (ListUtils.isEmpty(areas)) return false;
        return crewService.findByUserAndCrew(userId, crewId)
                .map(skipper -> {
                    skipper.setAreaGroups(
                        areas
                            .stream()
                            .map(ag -> TransformAreaGroup.fromDto(ag, true))
                            .collect(Collectors.toSet())
                    );
                    return crewService.save(skipper);
                })
                .isPresent();
	}

	/**
	 * Edit languages
	 *
     * @param crewId Crew id
	 * @param userId User id
	 * @param tags List of tags
	 */
	public boolean editTags(Long crewId, Long userId, List<TagDto> tags) {
        if (ListUtils.isEmpty(tags)) return false;
        return crewService.findByUserAndCrew(userId, crewId)
                .map(skipper -> {
                    skipper.setTags(
                        tags
                            .stream()
                            .map(TransformTag::fromDto)
                            .collect(Collectors.toSet())
                    );
                    return crewService.save(skipper);
                })
                .isPresent();
	}

	/**
	 * Edit phone
	 *
     * @param crewId Crew id
	 * @param userId User id
	 * @param phone The new Phone
	 */
	public boolean editPhone(Long crewId, Long userId, PhoneDto phone) {
        if (phone == null) return false;
        return crewService.findByUserAndCrew(userId, crewId)
                .map(skipper -> {
                    skipper.setPhone(TransformPhone.fromDto(phone));
                    return crewService.save(skipper);
                })
                .isPresent();
	}

	/**
	 * Edit date of birth
	 *
     * @param crewId Crew id
	 * @param userId User id
	 * @param birth The new Date of birth
	 */
	public boolean editBirth(Long crewId, Long userId, LocalDate birth) {
        if (birth == null) return false;
        return crewService.findByUserAndCrew(userId, crewId)
                .map(skipper -> {
                    skipper.setBirthday(birth);
                    return crewService.save(skipper);
                })
                .isPresent();
	}
}
