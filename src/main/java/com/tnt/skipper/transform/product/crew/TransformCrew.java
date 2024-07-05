package com.tnt.skipper.transform.product.crew;

import com.tnt.skipper.dto.booking.OfferDto;
import com.tnt.skipper.dto.product.crew.*;
import com.tnt.skipper.model.product.crew.Crew;
import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.file.UploadType;
import com.tnt.skipper.model.general.Product;
import com.tnt.skipper.model.product.crew.CrewStep;
import com.tnt.skipper.model.settings.CompanyDetails;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.model.user.UserDetails;
import com.tnt.skipper.service.book.BookServiceFactory;
import com.tnt.skipper.service.book.BookService;
import com.tnt.skipper.transform.TransformOptions;
import com.tnt.skipper.transform.TransformUser;
import com.tnt.skipper.transform.area.TransformAreaGroup;
import com.tnt.skipper.transform.TransformFile;
import com.tnt.skipper.transform.TransformPhone;
import com.tnt.skipper.transform.general.TransformTag;
import com.tnt.skipper.transform.settings.TransformCompanyDetails;
import com.tnt.skipper.utils.ListUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author TnT
 */
public class TransformCrew {

	/**
	 * Private constructor to hide the public implicit one
	 */
	private TransformCrew() {}

    public static final String[] SKIPPER_TEASER = { "id", "name", "types", "user.id", "user.photo", "insertedAt" };
    public static final String[] SKIPPER_PROFILE = {
            "id", "status", "insertedAt", "name", "bio", "types",
            "languages", "completedTrips", "requireApproval", "areaGroups", "licenceTypes",
            "qualifications", "tags", "cv", "user.photo", "galleryPhotos"
    };

    public static Crew get(Long id) {
        return Crew.builder()
                .id(id)
                .build();
    }

	public static Crew getNew(User user) {
		var crew = new Crew();
		crew.setStatus(Status.DRAFT);
        crew.setStep(CrewStep.STEP_0);
		crew.setUsers(new HashSet<>(Collections.singleton(user)));
		return crew;
	}

    // ====================
    // START CrewListingDto

    public static CrewListingTeaserDto toListingTeaserDto(Crew ent) {
        return CrewListingTeaserDto.builder()
                .id(ent.getId())
                .status(ent.getStatus())
                .name(ent.getName(true))
                .userPhoto(
                    ent.getUsers().stream()
                        .map(User::getUserDetails)
                        .flatMap(userDetails -> userDetails.getPhotos().stream())
                        .findFirst()
                        .map(TransformFile::toDto)
                        .orElse(null)
                )
                .build();
    }

    public static CrewListingDto toListingDtoMin(Crew ent) {
        CrewListingDto dto = CrewListingDto.builder()
                .id(ent.getId())
                .step(ent.getStep())
                .status(ent.getStatus())
                .types(new ArrayList<>(ent.getTypes()))
                .bio(ent.getBio())
                .phone(TransformPhone.toDto(ent.getPhone()))
                .birthday(ent.getBirthday())
                .build();

        if (!ListUtils.isEmpty(ent.getUsers())) {
            User user = ent.getUsers().iterator().next();
            dto.setName(user.getName());
            dto.setEmail(user.getCredentials().getEmail());
        }

        return dto;
    }

    public static CrewListingDto toListingDto(Crew ent) {
        if ( ent == null ) return null;
        var dto = new CrewListingDto();
        dto.setId(ent.getId());
        dto.setStatus(ent.getStatus());
        dto.setStep(ent.getStep());
        dto.setFirstName(
                ent.getUsers()
                        .stream()
                        .findFirst()
                        .map(User::getUserDetails)
                        .map(UserDetails::getFirstName)
                        .orElse(null)
        );
        dto.setLastName(
                ent.getUsers()
                        .stream()
                        .findFirst()
                        .map(User::getUserDetails)
                        .map(UserDetails::getLastName)
                        .orElse(null)
        );
        if (!ListUtils.isEmpty(ent.getUsers())) {
            User user = ent.getUsers().iterator().next();
            dto.setName(user.getName());
            dto.setEmail(user.getCredentials().getEmail());
        }
        dto.setBio(ent.getBio());
        dto.setPhone(TransformPhone.toDto(ent.getPhone()));
        dto.setBirthday(ent.getBirthday());
        dto.setTypes(new ArrayList<>(ent.getTypes()));
        dto.setLicenceTypes(new ArrayList<>(ent.getLicenceTypes()));
        dto.setUserPhoto(
                ent.getUsers().stream()
                        .map(User::getUserDetails)
                        .flatMap(userDetails -> userDetails.getPhotos().stream())
                        .findFirst()
                        .map(TransformFile::toDto)
                        .orElse(null)
        );
        if ( !ListUtils.isEmpty(ent.getQualifications()) ) {
            dto.setQualifications(
                    ent.getQualifications()
                            .stream()
                            .map(TransformCrewQualification::toDto)
                            .sorted(Comparator.comparing(CrewQualificationDto::getId))
                            .toList()
            );
        }
        if ( !ListUtils.isEmpty(ent.getLanguages()) ) {
            dto.setLanguages(new ArrayList<>(ent.getLanguages()));
        }
        if ( !ListUtils.isEmpty(ent.getAreaGroups()) ) {
            dto.setAreaGroups(ent.getAreaGroups()
                    .stream()
                    .map(TransformAreaGroup::toDtoPublic)
                    .toList()
            );
        }
        if ( !ListUtils.isEmpty(ent.getFiles()) ) {
            dto.setCv(ent.getFiles()
                    .stream()
                    .filter(file -> UploadType.CV.equals(file.getUploadType()))
                    .findFirst()
                    .map(TransformFile::toDto)
                    .orElse(null)
            );
            dto.setGalleryPhotos(ent.getFiles()
                    .stream()
                    .filter(file -> UploadType.GALLERY.equals(file.getUploadType()))
                    .map(TransformFile::toDto)
                    .toList()
            );
        }
        if ( !ListUtils.isEmpty(ent.getTags()) ) {
            dto.setTags(
                    ent.getTags()
                            .stream()
                            .map(TransformTag::toDto)
                            .toList()
            );
        }
        if ( ent.getCompany() != null ) {
            dto.setCompany(TransformCompanyDetails.toDto(ent.getCompany()));
        }
        if ( ent.getAvailability() != null ) {
            dto.setRequireApproval(ent.getAvailability().getRequireApproval());
        }
        return dto;
    }

    /**
     * Transform CrewListingDto to Crew
     * This method handles transformations for all crew listing steps.
     * That means that if dto properties are null we need to set from the entity so that we don't lose other step values.
     *
     * @param dto Dto from which to copy
     * @param ent Entity to which to copy
     */
    public static Crew copyFromDto(CrewListingDto dto, Crew ent, CompanyDetails company) {
        var crew = ent.copy();
        // Only allow step change if the new step is after to the current one
        if (dto.getStep() != null && dto.getStep().getOrder() > ent.getStep().getOrder()) crew.setStep(dto.getStep());
        if (StringUtils.hasText(dto.getBio())) crew.setBio(dto.getBio());
        if (dto.getBirthday() != null) crew.setBirthday(dto.getBirthday());
        if (dto.getPhone() != null) crew.setPhone(TransformPhone.update(dto.getPhone(), ent.getPhone()));
        if (!ListUtils.isEmpty(dto.getLicenceTypes())) crew.setLicenceTypes(new HashSet<>(dto.getLicenceTypes()));
        if (!ListUtils.isEmpty(dto.getTypes())) crew.setTypes(new HashSet<>(dto.getTypes()));
        if (!ListUtils.isEmpty(dto.getLanguages())) crew.setLanguages(new HashSet<>(dto.getLanguages()));

        // We only do the delete action here,
        // since adding new qualifications is being done with rest endpoint ProfileListingRest.addQualification
        if ( !ListUtils.isEmpty(dto.getQualifications()) ) {

            List<Long> qualificationIds = dto.getQualifications()
                .stream()
                .map(CrewQualificationDto::getId)
                .toList();

            crew.setQualifications(
                crew.getQualifications()
                    .stream()
                    .filter(assoc -> qualificationIds.contains(assoc.getId()))
                    .collect(Collectors.toSet())
            );
        }
        else {
            crew.setQualifications(Collections.emptySet());
        }

        if ( !ListUtils.isEmpty(dto.getAreaGroups()) ) {
            crew.setAreaGroups(
                dto.getAreaGroups()
                    .stream()
                    .map(ag -> TransformAreaGroup.fromDto(ag, true))
                    .collect(Collectors.toSet())
            );
        }

        if ( !ListUtils.isEmpty(dto.getTags()) ) {
            crew.setTags(
                dto.getTags()
                    .stream()
                    .map(TransformTag::fromDto)
                    .collect(Collectors.toSet())
            );
        }

        crew.setCompany(company);

        return crew;
    }

    // END CrewListingDto
    // ==================


    // =============
    // START CrewDto

    /**
     * Transform the Crew entity to a CrewDto object with the given options.
     *
     * @param skipper Crew
     * @param options TransformOptions
     * @return CrewDto
     */
    public static CrewDto toDto(Crew skipper, TransformOptions options) {
        return TransformCrew.toDto(skipper, Collections.emptyList(), null, options);
    }

    /**
     * Transform the Crew entity to a CrewDto object with the given options.
     *
     * @param skipper Crew
     * @param completedBookings Integer
     * @param options TransformOptions
     * @return CrewDto
     */
    public static CrewDto toDto(Crew skipper, Integer completedBookings, TransformOptions options) {
        return TransformCrew.toDto(skipper, Collections.emptyList(), completedBookings, options);
    }

    /**
     * Transform the Crew entity to a CrewDto object with the given options.
     *
     * @param skipper Crew
     * @param completedTrips Integer
     * @param options TransformOptions
     * @return CrewDto
     */
    public static CrewDto toDto(Crew skipper, List<LocalDate> days, Integer completedTrips, TransformOptions options) {
        if (skipper == null) return null;

        var requireApproval = (options.has("requireApproval") && skipper.getAvailability() != null)
            ? skipper.getAvailability().getRequireApproval()
            : null;

        var areaGroups = options.has("areaGroups")
            ? skipper.getAreaGroups()
                    .stream()
                    .map(TransformAreaGroup::toDtoPublic)
                    .toList()
            : null;

        var qualifications = options.has("qualifications")
            ? skipper.getQualifications()
                .stream()
                .map(TransformCrewQualification::toDto)
                .sorted(Comparator.comparing(CrewQualificationDto::getId))
                .toList()
            : null;

        var tags = options.has("tags")
            ? skipper.getTags()
                .stream()
                .map(TransformTag::toDto)
                .toList()
            : null;

        var cv = options.has("cv")
            ? skipper.getFiles()
                .stream()
                .filter(file -> UploadType.CV.equals(file.getUploadType()))
                .findFirst()
                .map(TransformFile::toDto)
                .orElse(null)
            : null;

        var galleryPhotos = options.has("galleryPhotos")
            ? skipper.getFiles()
                .stream()
                .filter(file -> UploadType.GALLERY.equals(file.getUploadType()))
                .map(TransformFile::toDto)
                .toList()
            : null;

        OfferDto offer = null;
        if (options.has("offer") && !ListUtils.isEmpty(days)) {
            BookService bookSkipperService = BookServiceFactory.get(Product.SKIPPER);
            var dates = Optional.ofNullable(skipper.getAvailability())
                    .map(Availability::getDates)
                    .orElse(null);

            offer = bookSkipperService.calculate(dates, days);
        }

        return CrewDto
                .builder()
                .id(options.has("id") ? skipper.getId() : null)
                .status(options.has("status") ? skipper.getStatus() : null)
                .insertedAt(options.has("insertedAt") ? skipper.getInsertedAt() : null)
                .name(options.has("name") ? skipper.getUser().map(User::getName).orElse(null) : null)
                .bio(options.has("bio") ? skipper.getBio() : null)
                .types(options.has("types") ? List.copyOf(skipper.getTypes()) : null)
                .languages(options.has("languages") ? List.copyOf(skipper.getLanguages()) : null)
                .completedTrips(options.has("completedTrips") ? completedTrips : null)
                .requireApproval(requireApproval)
                .areaGroups(areaGroups)
                .licenceTypes(options.has("licenceTypes") ? List.copyOf(skipper.getLicenceTypes()) : null)
                .qualifications(qualifications)
                .tags(tags)
                .cv(cv)
                .galleryPhotos(galleryPhotos)
                .user(TransformUser.toDto(skipper.getUser().orElse(null), options.getObject("user")))
                .offer(offer)
                .build();
    }

    // END CrewDto
    // ===========

	/**
	 * Transform Crew to CrewOverviewDto
	 *
	 * @param crew Crew to be transformed
	 * @return Transformed Crew
	 */
	public static CrewOverviewDto toCrewOverview(Crew crew, OfferDto offer) {
		return CrewOverviewDto.builder()
                .crew(TransformCrew.toDto(crew, TransformOptions.of(TransformCrew.SKIPPER_TEASER)))
				.offer(offer)
				.requireApproval(crew.getAvailability().getRequireApproval())
				.build();
	}
}
