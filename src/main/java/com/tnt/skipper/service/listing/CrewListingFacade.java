package com.tnt.skipper.service.listing;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tnt.skipper.dto.area.AreaGroupDto;
import com.tnt.skipper.dto.product.crew.CrewListingDto;
import com.tnt.skipper.dto.product.crew.CrewListingTeaserDto;
import com.tnt.skipper.dto.product.crew.PhoneDto;
import com.tnt.skipper.dto.file.MediaMetadata;
import com.tnt.skipper.dto.general.TagDto;
import com.tnt.skipper.model.product.crew.Crew;
import com.tnt.skipper.model.product.crew.assoc.CrewQualificationAssoc;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.file.SkippitFile;
import com.tnt.skipper.model.file.UploadType;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.repository.product.crew.assoc.UserCrewAssocRepository;
import com.tnt.skipper.service.product.crew.CrewService;
import com.tnt.skipper.service.file.UploadFacade;
import com.tnt.skipper.service.register.RegisterService;
import com.tnt.skipper.service.user.UserFacade;
import com.tnt.skipper.transform.TransformAreaGroup;
import com.tnt.skipper.transform.TransformPhone;
import com.tnt.skipper.transform.product.crew.TransformCrew;
import com.tnt.skipper.transform.product.crew.TransformQualification;
import com.tnt.skipper.transform.general.TransformTag;
import com.tnt.skipper.utils.ListUtils;
import com.tnt.skipper.validation.product.crew.CrewCreateLicenceValidation;
import com.tnt.skipper.validation.product.crew.CrewCreatePersonalValidation;
import com.tnt.skipper.validation.product.crew.CrewCreateProfileValidation;
import com.tnt.skipper.validation.product.crew.CrewCreateTypeValidation;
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
	private final CrewService crewService;
	private final RegisterService registerService;
	private final UserCrewAssocRepository userCrewAssocRepository;

	/**
	 * Constructor
	 *
	 * @param validator Validator
	 * @param crewService CrewService
     * @param uploadFacade UploadFacade
	 * @param registerService RegisterService
	 * @param userCrewAssocRepository UserCrewAssocRepository
	 */
	@Autowired
	public CrewListingFacade(
			Validator validator,
            UserFacade userFacade,
			CrewService crewService,
            UploadFacade uploadFacade,
			RegisterService registerService,
			UserCrewAssocRepository userCrewAssocRepository
	) {
		this.validator = validator;
        this.userFacade = userFacade;
		this.crewService = crewService;
        this.uploadFacade = uploadFacade;
		this.registerService = registerService;
		this.userCrewAssocRepository = userCrewAssocRepository;
	}

	/**
	 *
	 * @param userId The id of crew to get
	 * @return The CrewListingDto fetched
	 */
	public CrewListingDto get(Long userId) {
		Crew crew = crewService.findByUser(userId);
		return TransformCrew.toListingDto(crew);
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

		// Copy values from dto to crew
		var crew = TransformCrew.copyFromDto(dto, crewOld);
		crew = crewService.save(crew);
		logger.info("Update crew with id: {}", crew.getId());

		return crew;
	}

	/**
	 *
	 * @param userId Logged in user
	 * @param dto Business profile values to save
	 * @return The updated business profile
	 */
	public Set<ConstraintViolation<CrewListingDto>> submitForReview(Long userId, CrewListingDto dto) {

		Crew crew = saveDraft(userId, dto);
		Set<ConstraintViolation<CrewListingDto>> errors = validator.validate(dto,
                CrewCreateTypeValidation.class,
                CrewCreatePersonalValidation.class,
                CrewCreateProfileValidation.class,
                CrewCreateLicenceValidation.class
		);

		if (ListUtils.isEmpty(errors)) {
			crew.setStatus(Status.PENDING);
			crewService.save(crew);
		}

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
