package com.tnt.skipper.transform;

import com.tnt.skipper.dto.book.OfferDto;
import com.tnt.skipper.dto.business.profile.*;
import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.file.UploadType;
import com.tnt.skipper.model.general.Product;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.model.user.UserDetails;
import com.tnt.skipper.service.book.BookingServiceFactory;
import com.tnt.skipper.service.book.BookingService;
import com.tnt.skipper.transform.general.TransformTag;
import com.tnt.skipper.utils.ListUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author TnT
 */
public class TransformProfile {

	/**
	 * Private constructor to hide the public implicit one
	 */
	private TransformProfile() {}

    public static Account get(Long id) {
        return Account.builder()
                .id(id)
                .build();
    }

	public static Account getNew(User user) {
		var account = new Account();
		account.setStatus(Status.DRAFT);
		account.setUsers(new HashSet<>(Collections.singleton(user)));
		return account;
	}

	public static ProfileTeaserDto toAccountTeaser(Account ent, List<LocalDate> days) {
		var user = ent.getUsers().iterator().next();
		BookingService bookSkipperService = BookingServiceFactory.get(Product.SKIPPER);

        var userImage = user.getUserDetails().getPhotos()
                .stream()
                .findFirst()
                .map(TransformFile::toDto)
                .orElse(null);

        var periods = Optional.ofNullable(ent.getAvailability())
                .map(Availability::getAvailabilityPeriods)
                .orElse(null);

		return ProfileTeaserDto.builder()
				.id(ent.getId())
				.name(user.getName())
				.types(new ArrayList<>(ent.getTypes()))
				.userPhoto(userImage)
				.insertedAt(ent.getInsertedAt())
				.offer(bookSkipperService.calculate(periods, days))
				.build();
	}

	/**
	 * Transform AccountDto to Account
	 *
	 * @param dto Dto to be transformed
	 * @return The transformed BusinessAccount
	 */
	public static Account fromDto(ProfileDto dto) {
		if ( dto == null ) return null;
		Account ent = new Account();
        ent.setId(dto.getId());
		ent.setBio(
            Optional.ofNullable(dto.getBio())
                .map(String::trim)
                .orElse(null)
        );
		ent.setPhone(TransformPhone.fromDto(dto.getPhone()));
		ent.setBirthday(dto.getBirthday());
		if (dto.getTags() != null) {
			ent.setTags(dto.getTags()
					.stream()
					.map(TransformTag::fromDto)
					.collect(Collectors.toSet())
			);
		}
		return ent;
	}

	/**
	 * Transform Account to SkipperDto
	 *
	 * @param ent Account entity to be transformed
	 * @return The transformed SkipperDto
	 */
	public static SkipperDto toSkipper(Account ent) {
		if (ent == null) return null;
		User user = ent.getUsers().iterator().next();
		return SkipperDto
				.builder()
				.id(ent.getId())
				.status(ent.getStatus())
				.insertedAt(ent.getInsertedAt())
				.name(user.getName())
				.bio(ent.getBio())
				.types(List.copyOf(ent.getTypes()))
				.languages(List.copyOf(ent.getLanguages()))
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
						.map(TransformProfileQualification::toDto)
						.sorted(Comparator.comparing(ProfileQualificationDto::getId))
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

    public static CrewListingTeaserDto toListingTeaserDto(Account ent) {
        return CrewListingTeaserDto.builder()
            .id(ent.getId())
            .status(ent.getStatus())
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

	public static ProfileCreateDto toCreateDto(Account ent) {
		if ( ent == null ) return null;
		var dto = new ProfileCreateDto();
        dto.setId(ent.getId());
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
					.map(TransformProfileQualification::toDto)
					.sorted(Comparator.comparing(ProfileQualificationDto::getId))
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
		return dto;
	}

	/**
	 * Transform Account to AccountDto
	 *
	 * @param ent Account entity to be transformed
	 * @return The transformed dto
	 */
	public static ProfileDto toDtoMin(Account ent) {
		ProfileDto dto = new ProfileDto();
		return TransformProfile.toDtoMin(dto, ent);
	}

	/**
	 * Transform Account to AccountDto
	 *
	 * @param dto AccountDto where to to copy the entity
	 * @param ent Account entity to be transformed
	 * @return The transformed dto
	 */
	public static ProfileDto toDtoMin(ProfileDto dto, Account ent) {
        dto.setId(ent.getId());
		dto.setStatus(ent.getStatus());
		dto.setBio(ent.getBio());
		dto.setPhone(TransformPhone.toDto(ent.getPhone()));
		dto.setBirthday(ent.getBirthday());
		dto.setTypes(new ArrayList<>(ent.getTypes()));
		dto.setName(
            !ListUtils.isEmpty(ent.getUsers())
                ? ent.getUsers().iterator().next().getName()
                : null
        );
		dto.setEmail(
			ent.getUsers()
				.stream()
				.findFirst()
				.orElse(new User())
				.getCredentials()
				.getEmail()
		);
		return dto;
	}

	/**
	 * Transform Account to AccountDto
	 *
	 * @param ent Account entity to be transformed
	 * @return The transformed dto
	 */
	public static ProfileDto toDto(Account ent) {
		if ( ent == null ) return null;
		ProfileDto dto = TransformProfile.toDtoMin(ent);
		dto.setLicenceTypes(new ArrayList<>(ent.getLicenceTypes()));
		if ( ent.getAvailability() != null ) {
			dto.setRequireApproval(ent.getAvailability().getRequireApproval());
		}
		if ( !ListUtils.isEmpty(ent.getQualifications()) ) {
			dto.setQualifications(
				ent.getQualifications()
					.stream()
					.map(TransformProfileQualification::toDto)
					.sorted(Comparator.comparing(ProfileQualificationDto::getId))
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
		return dto;
	}

	/**
	 * Transform AccountDto to Account
	 * This method handles transformations for all profile listing steps.
	 * That means that if dto properties are null we need to set from the entity so that we don't lose other step values.
	 *
	 * @param dto Dto from which to copy
	 * @param ent Entity to which to copy
	 */
	public static Account copyFromDto(ProfileCreateDto dto, Account ent) {
		var account = ent.copy();
		account.setPhone(TransformPhone.update(dto.getPhone(), ent.getPhone()));
		if (StringUtils.hasText(dto.getBio())) account.setBio(dto.getBio());
		if (dto.getBirthday() != null) account.setBirthday(dto.getBirthday());
		if (!ListUtils.isEmpty(dto.getLicenceTypes())) account.setLicenceTypes(new HashSet<>(dto.getLicenceTypes()));
		if (!ListUtils.isEmpty(dto.getTypes())) account.setTypes(new HashSet<>(dto.getTypes()));
		if (!ListUtils.isEmpty(dto.getLanguages())) account.setLanguages(new HashSet<>(dto.getLanguages()));

        // We only do the delete action here,
        // since adding new qualifications is being done with rest endpoint ProfileListingRest.addQualification
		if ( !ListUtils.isEmpty(dto.getQualifications()) ) {

            List<Long> qualificationIds = dto.getQualifications()
                    .stream()
                    .map(ProfileQualificationDto::getId)
                    .toList();

            account.setQualifications(
                account.getQualifications()
                    .stream()
                    .filter(assoc -> qualificationIds.contains(assoc.getId()))
                    .collect(Collectors.toSet())
            );
		}
        else {
            account.setQualifications(Collections.emptySet());
        }

		if ( !ListUtils.isEmpty(dto.getAreaGroups()) ) {
			account.setAreaGroups(
				dto.getAreaGroups()
					.stream()
					.map(ag -> TransformAreaGroup.fromDto(ag, true))
					.collect(Collectors.toSet())
			);
		}

		if ( !ListUtils.isEmpty(dto.getTags()) ) {
			account.setTags(
				dto.getTags()
					.stream()
					.map(TransformTag::fromDto)
					.collect(Collectors.toSet())
			);
		}

		return account;
	}

	/**
	 * Transform Account to SkipperOverviewDto
	 *
	 * @param skipper Account to be transformed
	 * @return Transformed Account
	 */
	public static SkipperOverviewDto toSkipperOverview(Account skipper, OfferDto offer) {
		return SkipperOverviewDto.builder()
				.id(skipper.getId())
				.name(skipper.getName())
				.userPhoto(
					skipper
						.getUsers()
						.stream().findFirst()
						.map(User::getUserDetails)
						.map(UserDetails::getPhotos)
						.orElse(Collections.emptySet())
						.stream().findFirst()
						.map(TransformFile::toDto)
						.orElse(null)
				)
				.requireApproval(skipper.getAvailability().getRequireApproval())
				.offer(offer)
				.build();
	}
}
