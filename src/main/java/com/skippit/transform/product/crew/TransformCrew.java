package com.skippit.transform.product.crew;

import com.skippit.service.file.storage.MediaUrls;

import com.skippit.dto.product.crew.CrewDto;
import com.skippit.dto.product.crew.CrewListingDto;
import com.skippit.dto.product.crew.CrewListingTeaserDto;
import com.skippit.dto.product.crew.CrewQualificationDto;
import com.skippit.model.availability.Availability;
import com.skippit.model.base.Status;
import com.skippit.model.book.Offer;
import com.skippit.model.file.UploadType;
import com.skippit.model.product.ProductType;
import com.skippit.model.product.crew.Crew;
import com.skippit.model.product.crew.CrewStep;
import com.skippit.model.settings.CompanyDetails;
import com.skippit.model.user.User;
import com.skippit.service.book.BookService;
import com.skippit.service.book.BookServiceFactory;
import com.skippit.transform.TransformFile;
import com.skippit.transform.TransformOptions;
import com.skippit.transform.TransformPhone;
import com.skippit.transform.area.TransformAreaGroup;
import com.skippit.transform.booking.TransformOffer;
import com.skippit.transform.general.TransformTag;
import com.skippit.transform.location.TransformLocation;
import com.skippit.transform.product.TransformProduct;
import com.skippit.transform.settings.TransformCompanyDetails;
import com.skippit.utils.ListUtils;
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
            "languages", "completedTrips", "requireApproval", "regions", "areaGroups", "licenceTypes",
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
		crew.setUser(user);
		return crew;
	}

    // ====================
    // START CrewListingDto

    public static CrewListingTeaserDto toListingTeaserDto(Crew ent, MediaUrls mediaUrls) {
        return CrewListingTeaserDto.builder()
                .id(ent.getId())
                .status(ent.getStatus())
                .name(ent.getName(true))
                .userPhoto(
                    ent.getUser()
                        .getUserDetails()
                        .getPhotos()
                        .stream()
                        .findFirst()
                        .map(mediaItem -> TransformFile.toImage(mediaItem, mediaUrls))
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

        if (ent.getUser() != null) {
            dto.setName(ent.getUser().getName());
            dto.setEmail(ent.getUser().getCredentials().getEmail());
        }

        return dto;
    }

    public static CrewListingDto toListingDto(Crew ent, MediaUrls mediaUrls) {
        if ( ent == null ) return null;
        var dto = new CrewListingDto();
        dto.setId(ent.getId());
        dto.setStatus(ent.getStatus());
        dto.setStep(ent.getStep());
        dto.setFirstName(ent.getUser().getUserDetails().getFirstName());
        dto.setLastName(ent.getUser().getUserDetails().getLastName());
        if (ent.getUser() != null) {
            dto.setName(ent.getUser().getName());
            dto.setEmail(ent.getUser().getCredentials().getEmail());
        }
        dto.setBio(ent.getBio());
        dto.setPhone(TransformPhone.toDto(ent.getPhone()));
        dto.setBirthday(ent.getBirthday());
        dto.setTypes(new ArrayList<>(ent.getTypes()));
        dto.setLicenceTypes(new ArrayList<>(ent.getLicenceTypes()));
        dto.setUserPhoto(
            ent.getUser()
                .getUserDetails()
                .getPhotos()
                .stream()
                .findFirst()
                .map(mediaItem -> TransformFile.toImage(mediaItem, mediaUrls))
                .orElse(null)
        );
        if ( !ListUtils.isEmpty(ent.getQualifications()) ) {
            dto.setQualifications(
                ent.getQualifications()
                    .stream()
                    .map(mediaItem -> TransformCrewQualification.toDto(mediaItem, mediaUrls))
                    .sorted(Comparator.comparing(CrewQualificationDto::getId))
                    .toList()
            );
        }
        if ( !ListUtils.isEmpty(ent.getLanguages()) ) {
            dto.setLanguages(new ArrayList<>(ent.getLanguages()));
        }
        if ( !ListUtils.isEmpty(ent.getRegions()) ) {
            dto.setRegions(
                ent.getRegions()
                    .stream()
                    .map(region -> TransformLocation.toDto(region, Locale.ENGLISH, TransformOptions.of("id", "code", "name")))
                    .toList()
            );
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
                    .map(mediaItem -> TransformFile.toDto(mediaItem, mediaUrls))
                    .orElse(null)
            );
            dto.setGalleryPhotos(ent.getFiles()
                    .stream()
                    .filter(file -> UploadType.GALLERY.equals(file.getUploadType()))
                    .map(mediaItem -> TransformFile.toImage(mediaItem, mediaUrls))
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
            dto.setCompany(TransformCompanyDetails.toDto(ent.getCompany(), mediaUrls));
        }
        if ( ent.getAvailability() != null ) {
            dto.setRequireApproval(ent.getAvailability().getRequireApproval());
        }
        return dto;
    }

    public static CrewListingDto toAdminListingDto(Crew ent, MediaUrls mediaUrls) {
        CrewListingDto dto = TransformCrew.toListingDto(ent, mediaUrls);
        if (!ListUtils.isEmpty(ent.getFiles())) {
            dto.setIdPhotos(ent.getFiles()
                    .stream()
                    .filter(file -> UploadType.IDENTITY_CARD.equals(file.getUploadType()))
                    .map(mediaItem -> TransformFile.toImage(mediaItem, mediaUrls))
                    .toList()
            );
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

        if ( !ListUtils.isEmpty(dto.getRegions()) ) {
            crew.setRegions(
                dto.getRegions()
                    .stream()
                    .map(TransformLocation::fromDto)
                    .collect(Collectors.toSet())
            );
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
    public static CrewDto toDto(Crew skipper, TransformOptions options, MediaUrls mediaUrls) {
        return TransformCrew.toDto(skipper, Collections.emptyList(), null, options, mediaUrls);
    }

    /**
     * Transform the Crew entity to a CrewDto object with the given options.
     *
     * @param skipper Crew
     * @param completedBookings Integer
     * @param options TransformOptions
     * @return CrewDto
     */
    public static CrewDto toDto(Crew skipper, Integer completedBookings, TransformOptions options, MediaUrls mediaUrls) {
        return TransformCrew.toDto(skipper, Collections.emptyList(), completedBookings, options, mediaUrls);
    }

    /**
     * Transform the Crew entity to a CrewDto object with the given options.
     *
     * @param skipper Crew
     * @param completedTrips Integer
     * @param options TransformOptions
     * @return CrewDto
     */
    public static CrewDto toDto(Crew skipper, List<LocalDate> days, Integer completedTrips, TransformOptions options, MediaUrls mediaUrls) {
        if (skipper == null) return null;

//        Locale locale = StringUtils.hasText(localeString) ? Locale.of(localeString) : Locale.ENGLISH;
        Locale locale = Locale.ENGLISH;

        var requireApproval = (options.has("requireApproval") && skipper.getAvailability() != null)
            ? skipper.getAvailability().getRequireApproval()
            : null;

        var regions = options.has("regions")
            ? skipper.getRegions()
                .stream()
                .map(region -> TransformLocation.toDto(region, locale, TransformLocation.PUBLIC_REGION_OPTIONS))
                .toList()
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
                .map(mediaItem -> TransformCrewQualification.toDto(mediaItem, mediaUrls))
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
                .map(mediaItem -> TransformFile.toDto(mediaItem, mediaUrls))
                .orElse(null)
            : null;

        var galleryPhotos = options.has("galleryPhotos")
            ? skipper.getFiles()
                .stream()
                .filter(file -> UploadType.GALLERY.equals(file.getUploadType()))
                .map(mediaItem -> TransformFile.toImage(mediaItem, mediaUrls))
                .toList()
            : null;

        Offer offer = null;
        if (options.has("offer") && !ListUtils.isEmpty(days)) {
            BookService bookSkipperService = BookServiceFactory.get(ProductType.SKIPPER);
            var dates = Optional.ofNullable(skipper.getAvailability())
                    .map(Availability::getDates)
                    .orElse(null);

            offer = bookSkipperService.createOffer(dates, days);
        }

        return ((CrewDto) TransformProduct.toDto(skipper, options, mediaUrls)).toBuilder()
                .name(options.has("name") && skipper.getUser() != null ? skipper.getUser().getName() : null)
                .bio(options.has("bio") ? skipper.getBio() : null)
                .types(options.has("types") ? List.copyOf(skipper.getTypes()) : null)
                .languages(options.has("languages") ? List.copyOf(skipper.getLanguages()) : null)
                .completedTrips(options.has("completedTrips") ? completedTrips : null)
                .requireApproval(requireApproval)
                .regions(regions)
                .areaGroups(areaGroups)
                .licenceTypes(options.has("licenceTypes") ? List.copyOf(skipper.getLicenceTypes()) : null)
                .qualifications(qualifications)
                .tags(tags)
                .cv(cv)
                .galleryPhotos(galleryPhotos)
                .offer(TransformOffer.toDto(offer))
                .build();
    }

    // END CrewDto
    // ===========
}
