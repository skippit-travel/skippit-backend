package com.skippit.service.listing;

import com.skippit.service.file.storage.MediaUrls;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.skippit.dto.area.AreaGroupDto;
import com.skippit.dto.file.MediaMetadata;
import com.skippit.dto.general.TagDto;
import com.skippit.dto.location.RegionDto;
import com.skippit.dto.product.crew.CrewListingDto;
import com.skippit.dto.product.crew.CrewListingTeaserDto;
import com.skippit.dto.product.crew.PhoneDto;
import com.skippit.model.base.Status;
import com.skippit.model.file.SkippitFile;
import com.skippit.model.file.UploadType;
import com.skippit.model.language.Language;
import com.skippit.model.product.crew.Crew;
import com.skippit.model.product.crew.CrewStep;
import com.skippit.model.product.crew.assoc.CrewQualificationAssoc;
import com.skippit.model.settings.CompanyDetails;
import com.skippit.security.model.AuthUser;
import com.skippit.service.availability.AvailabilityService;
import com.skippit.service.file.UploadFacade;
import com.skippit.service.product.ProductFacade;
import com.skippit.service.product.crew.CrewService;
import com.skippit.service.settings.CompanyDetailsService;
import com.skippit.service.user.UserFacade;
import com.skippit.transform.TransformAvailability;
import com.skippit.transform.TransformPhone;
import com.skippit.transform.area.TransformAreaGroup;
import com.skippit.transform.general.TransformTag;
import com.skippit.transform.location.TransformLocation;
import com.skippit.transform.product.crew.TransformCrew;
import com.skippit.transform.product.crew.TransformQualification;
import com.skippit.transform.settings.TransformCompanyDetails;
import com.skippit.utils.ListUtils;
import com.skippit.validation.groups.product.crew.*;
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
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author TnT
 */
@Service(SkippersListingFacade.SPRING_KEY)
public class SkippersListingFacade {
    private final MediaUrls mediaUrls;

	public static final String SPRING_KEY = "com.skippit.service.listing.SkippersListingFacade";
	private final Logger logger = LoggerFactory.getLogger(SkippersListingFacade.class);

	private final Validator validator;
    private final UserFacade userFacade;
	private final CrewService crewService;
    private final UploadFacade uploadFacade;
    private final ProductFacade productFacade;
    private final AvailabilityService availabilityService;
    private final CompanyDetailsService companyDetailsService;

    /**
     * Constructor
     *
     * @param validator Validator
     * @param userFacade UserFacade
     * @param crewService CrewService
     * @param uploadFacade UploadFacade
     * @param productFacade ProductFacade
     * @param availabilityService AvailabilityService
     * @param companyDetailsService CompanyDetailService
     */
	@Autowired
	public SkippersListingFacade(
			Validator validator,
            UserFacade userFacade,
			CrewService crewService,
            UploadFacade uploadFacade,
            ProductFacade productFacade,
            AvailabilityService availabilityService,
            CompanyDetailsService companyDetailsService
	, MediaUrls mediaUrls) {
        this.mediaUrls = mediaUrls;
		this.validator = validator;
        this.userFacade = userFacade;
		this.crewService = crewService;
        this.uploadFacade = uploadFacade;
        this.productFacade = productFacade;
        this.availabilityService = availabilityService;
        this.companyDetailsService = companyDetailsService;
	}

    /**
     * Determines if the specified user is the owner of a skipper identified by the skipperId.
     *
     * @param user the AuthUser object representing the user whose ownership status is to be verified
     * @param skipperId the unique identifier of the skipper to check ownership against
     * @return boolean
     */
    public boolean isOwner(AuthUser user, Long skipperId) {
        return crewService.isOwner(user, skipperId);
    }

    /**
     * Retrieves the status of a crew for a given user and crew ID.
     *
     * @param userId the unique identifier of the user
     * @param crewId the unique identifier of the crew
     * @return Status
     */
    public Status getStatus(Long userId, Long crewId) {
        return crewService.findByUserAndCrew(userId, crewId)
                .map(Crew::getStatus)
                .orElse(null);
    }

    /**
     * Retrieves the name of a crew member based on the given user ID and skipper ID.
     *
     * @param userId the ID of the user
     * @param skipperId the ID of the skipper
     * @return String
     */
    public String getName(Long userId, Long skipperId) {
        return crewService.findByUserAndCrew(userId, skipperId)
                .map(Crew::getName)
                .orElse(null);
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
                .map(mediaItem -> TransformCrew.toListingTeaserDto(mediaItem, mediaUrls));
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
     * (Currently, only if there are no other listings for user. We don't support multiple listings yet.)
     *
     * @param userId User id
     * @return Crew
     */
    public Optional<Crew> createDraft(Long userId) {
        if (productFacade.hasListings(userId)) {
            return Optional.empty();
        }
        return userFacade.convertToBusiness(userId)
            .map(TransformCrew::getNew)
            .map(crewService::save)
            .map(skipper -> {
                skipper.setAvailability(availabilityService.save(TransformAvailability.get(skipper)));
                return skipper;
            });
    }

	/**
	 *
     * @param userId Logged in user
	 * @param crewId Crew id
	 * @param dto Crew values to save
	 * @return The updated crew
	 */
	public Optional<Crew> saveDraft(Long userId, Long crewId, CrewListingDto dto) {

        // Get the crew from database
        var crewOld = crewService.findByUserAndCrew(userId, crewId)
                .orElse(null);

		if (crewOld == null || !Status.DRAFT.equals(crewOld.getStatus())) {
			return Optional.empty();
		}

        // Update name
        userFacade.updateName(userId, dto.getFirstName(), dto.getLastName());

        // Save company details
        CompanyDetails company = null;
        if (dto.getCompany() != null) {
            CompanyDetails companyFromDB = null;
            if (dto.getCompany().getId() != null) {
                companyFromDB = companyDetailsService.findOneByIdAndUserId(dto.getCompany().getId(), userId).orElse(null);
                if (companyFromDB == null) {
                    return Optional.empty();
                }
            }

            if (companyFromDB == null || Status.DRAFT.equals(companyFromDB.getStatus())) {
                // If company status is DRAFT, save company details here
                company = TransformCompanyDetails.fromDto(dto.getCompany(), crewOld.getUser());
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

		return Optional.of(crew);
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

        CrewListingDto values = TransformCrew.toListingDto(crew, mediaUrls);
        ObjectNode errors = validate(values);
        if (!errors.isEmpty()) return errors;

        // If company is draft, update status to active
        CompanyDetails company = crew.getCompany();
        if (company != null && Status.DRAFT.equals(company.getStatus())) {
            company.setStatus(Status.ACTIVE);
            companyDetailsService.save(company);
        }

        // Upload the identification photo
        MediaMetadata frontMediaMeta = mapper.readValue(frontMeta, MediaMetadata.class);
        MediaMetadata backMediaMeta = mapper.readValue(backMeta, MediaMetadata.class);
        SkippitFile frontSkippitFile = uploadFacade.upload(crewId, UploadType.IDENTITY_CARD, frontFile, frontMediaMeta);
        SkippitFile backSkippitFile = uploadFacade.upload(crewId, UploadType.IDENTITY_CARD, backFile, backMediaMeta);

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
                .orElse(null);

        if (crewOld == null || !Status.DRAFT.equals(crewOld.getStatus())) {
            return Collections.emptySet();
        }

        ObjectMapper mapper = new ObjectMapper();
        MediaMetadata mediaMeta = mapper.readValue(meta, MediaMetadata.class);

        // Upload the qualification photo
        SkippitFile skippitFile = uploadFacade.upload(crewId, UploadType.QUALIFICATION, file, mediaMeta);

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
     * @param skipperId The ID of the skipper to be deleted
     * @param userId    The ID of the user associated with the crew
     * @return true if the crew was successfully deleted, false otherwise
     */
    public boolean delete(Long skipperId, Long userId) {
        return crewService.deleteCrew(skipperId, userId) > 0;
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
     * @return boolean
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
     * Updates the regions associated with a crew member, identified by the given crew ID and user ID.
     * If the provided list of regions is empty or if no matching crew member is found, the operation will not proceed.
     *
     * @param crewId the unique identifier of the crew
     * @param userId the unique identifier of the user
     * @param regions a list of RegionDto objects representing the new regions to associate with the crew member
     * @return boolean
     */
    public boolean editRegions(Long crewId, Long userId, List<RegionDto> regions) {
        if (ListUtils.isEmpty(regions)) return false;
        return crewService.findByUserAndCrew(userId, crewId)
                .map(skipper -> {
                    skipper.setRegions(
                        regions
                            .stream()
                            .map(TransformLocation::fromDto)
                            .collect(Collectors.toSet())
                    );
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
     * @return boolean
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
