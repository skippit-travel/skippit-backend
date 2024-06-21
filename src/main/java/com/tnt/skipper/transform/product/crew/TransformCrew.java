package com.tnt.skipper.transform.product.crew;

import com.tnt.skipper.dto.book.OfferDto;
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
import com.tnt.skipper.service.book.BookingServiceFactory;
import com.tnt.skipper.service.book.BookingService;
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

	public static CrewTeaserDto toTeaser(Crew ent, List<LocalDate> days, Integer completedBookings) {
		var user = ent.getUsers().iterator().next();
		BookingService bookSkipperService = BookingServiceFactory.get(Product.SKIPPER);

        var userImage = user.getUserDetails().getPhotos()
                .stream()
                .findFirst()
                .map(TransformFile::toDto)
                .orElse(null);

        var dates = Optional.ofNullable(ent.getAvailability())
                .map(Availability::getDates)
                .orElse(null);

		return CrewTeaserDto.builder()
				.id(ent.getId())
				.name(user.getName())
				.types(new ArrayList<>(ent.getTypes()))
				.userPhoto(userImage)
                .completedTrips(completedBookings)
				.offer(bookSkipperService.calculate(dates, days))
				.insertedAt(ent.getInsertedAt())
				.build();
	}

    /**
     * Transform Crew to CrewDto
     *
     * @param ent Crew entity to be transformed
     * @return The transformed CrewDto
     */
    public static CrewDto toDtoMin(Crew ent) {
        CrewDto dto = new CrewDto();
        dto.setId(ent.getId());
        dto.setStatus(ent.getStatus());
        dto.setBio(ent.getBio());
        dto.setTypes(new ArrayList<>(ent.getTypes()));
        if (!ListUtils.isEmpty(ent.getUsers())) {
            dto.setName(ent.getUsers().iterator().next().getName());
        }
        return dto;
    }

    /**
     * Transform Crew to CrewDto with minimal data for a teaser without price
     *
     * @param ent Crew
     * @return CrewDto
     */
    public static CrewDto toTeaser(Crew ent) {
        var user = ent.getUsers().iterator().next();
        var userImage = user.getUserDetails().getPhotos()
                .stream()
                .findFirst()
                .map(TransformFile::toDto)
                .orElse(null);

        return CrewDto.builder()
                .id(ent.getId())
                .name(user.getName())
                .types(new ArrayList<>(ent.getTypes()))
                .userPhoto(userImage)
                .insertedAt(ent.getInsertedAt())
                .build();
    }

	/**
	 * Transform Crew to CrewDto
	 *
	 * @param ent Crew entity to be transformed
	 * @return The transformed CrewDto
	 */
	public static CrewDto toSkipper(Crew ent, Integer completedTrips) {
		if (ent == null) return null;
		User user = ent.getUsers().iterator().next();
		return CrewDto
				.builder()
				.id(ent.getId())
				.status(ent.getStatus())
				.insertedAt(ent.getInsertedAt())
				.name(user.getName())
				.bio(ent.getBio())
				.types(List.copyOf(ent.getTypes()))
				.languages(List.copyOf(ent.getLanguages()))
                .completedTrips(completedTrips)
				.requireApproval(ent.getAvailability() != null ? ent.getAvailability().getRequireApproval() : null)
				.areaGroups(
					ent.getAreaGroups()
						.stream()
						.map(TransformAreaGroup::toDtoPublic)
                        .toList()
				)
				.licenceTypes(List.copyOf(ent.getLicenceTypes()))
				.qualifications(
					ent.getQualifications()
						.stream()
						.map(TransformCrewQualification::toDto)
						.sorted(Comparator.comparing(CrewQualificationDto::getId))
                        .toList()
				)
				.tags(
					ent.getTags()
						.stream()
						.map(TransformTag::toDto)
                        .toList()
				)
				.cv(ent.getFiles()
						.stream()
						.filter(file -> UploadType.CV.equals(file.getUploadType()))
						.findFirst()
						.map(TransformFile::toDto)
						.orElse(null)
				)
				.userPhoto(user.getUserDetails().getPhotos()
						.stream()
						.findFirst()
						.map(TransformFile::toDto)
						.orElse(null)
				)
				.galleryPhotos(ent.getFiles()
						.stream()
						.filter(file -> UploadType.GALLERY.equals(file.getUploadType()))
						.map(TransformFile::toDto)
                        .toList()
				)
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
                .crew(TransformCrew.toTeaser(crew))
				.offer(offer)
				.requireApproval(crew.getAvailability().getRequireApproval())
				.build();
	}
}
