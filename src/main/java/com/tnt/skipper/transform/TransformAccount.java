package com.tnt.skipper.transform;

import com.tnt.skipper.dto.business.profile.*;
import com.tnt.skipper.dto.book.OfferDto;
import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.model.area.AreaGroup;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.file.UploadType;
import com.tnt.skipper.model.general.Product;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.book.BookFactory;
import com.tnt.skipper.service.book.BookService;
import com.tnt.skipper.transform.general.TransformTag;
import com.tnt.skipper.utils.ListUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author TnT
 */
public class TransformAccount {

	/**
	 * Private constructor to hide the public implicit one
	 */
	private TransformAccount() {}

	public static Account getNew() {
		var account = new Account();
		account.setStatus(Status.DRAFT);
		return account;
	}

	public static ProfileTeaserDto toAccountTeaser(Account ent, List<LocalDate> days) {
		var user = ent.getUsers().iterator().next();
		BookService bookSkipperService = BookFactory.get(Product.SKIPPER);

		return ProfileTeaserDto.builder()
				.id(ent.getId())
				.name(user.getName())
				.types(new ArrayList<>(ent.getTypes()))
				.userPhoto(user.getUserDetails().getPhotos()
						.stream()
						.findFirst()
						.map(TransformFile::toDto)
						.orElse(null)
				)
				.insertedAt(ent.getInsertedAt())
				.offer(bookSkipperService.calculate(ent.getAvailabilityConfig().getAvailabilities(), days))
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
		ent = TransformBase.fromDto(ent, dto);
		ent.setBio(StringUtils.trimWhitespace(dto.getBio()));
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
		User user = ent.getUsers().iterator().next();
		return SkipperDto
				.builder()
				.id(ent.getId())
				.insertedAt(ent.getInsertedAt())
				.name(user.getName())
				.bio(ent.getBio())
				.types(List.copyOf(ent.getTypes()))
				.languages(List.copyOf(ent.getLanguages()))
				.requireApproval(ent.getAvailabilityConfig().getRequireApproval())
				.areaGroups(
					ent.getAreaGroups()
						.stream()
						.map(TransformAreaGroup::toDtoPublic)
						.collect(Collectors.toList())
				)
				.licenceTypes(List.copyOf(ent.getLicenceTypes()))
				.qualifications(
					ent.getQualifications()
						.stream()
						.map(TransformQualification::toDto)
						.collect(Collectors.toList())
				)
				.tags(
					ent.getTags()
						.stream()
						.map(TransformTag::toDto)
						.collect(Collectors.toList())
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
				.licencePhotos(ent.getFiles()
						.stream()
						.filter(file -> UploadType.LICENCE.equals(file.getUploadType()))
						.map(TransformFile::toDto)
						.collect(Collectors.toList())
				)
				.galleryPhotos(ent.getFiles()
						.stream()
						.filter(file -> UploadType.ACCOUNT.equals(file.getUploadType()))
						.map(TransformFile::toDto)
						.collect(Collectors.toList())
				)
				.build();
	}

	public static ProfileCreateDto toCreateDto(Account ent) {
		if ( ent == null ) return null;
		var dto = new ProfileCreateDto();
		TransformBase.toDto(dto, ent);
		dto.setBio(ent.getBio());
		dto.setPhone(TransformPhone.toDto(ent.getPhone()));
		dto.setBirthday(ent.getBirthday());
		dto.setTypes(new ArrayList<>(ent.getTypes()));
		dto.setLicenceTypes(new ArrayList<>(ent.getLicenceTypes()));
		if ( !ListUtils.isEmpty(ent.getQualifications()) ) {
			dto.setQualifications(
					ent.getQualifications()
							.stream()
							.map(TransformQualification::toDto)
							.collect(Collectors.toList())
			);
		}
		if ( !ListUtils.isEmpty(ent.getLanguages()) ) {
			dto.setLanguages(new ArrayList<>(ent.getLanguages()));
		}
		if ( !ListUtils.isEmpty(ent.getAreaGroups()) ) {
			dto.setAreaGroups(ent.getAreaGroups().stream().map(TransformAreaGroup::toDtoPublic).collect(Collectors.toList()));
		}
		if ( !ListUtils.isEmpty(ent.getFiles()) ) {
			dto.setCv(ent.getFiles()
					.stream()
					.filter(file -> UploadType.CV.equals(file.getUploadType()))
					.findFirst()
					.map(TransformFile::toDto)
					.orElse(null)
			);
			dto.setLicencePhotos(ent.getFiles()
					.stream()
					.filter(file -> UploadType.LICENCE.equals(file.getUploadType()))
					.map(TransformFile::toDto)
					.collect(Collectors.toList())
			);
			dto.setGalleryPhotos(ent.getFiles()
					.stream()
					.filter(file -> UploadType.ACCOUNT.equals(file.getUploadType()))
					.map(TransformFile::toDto)
					.collect(Collectors.toList())
			);
		}
		if ( !ListUtils.isEmpty(ent.getTags()) ) {
			dto.setTags(
					ent.getTags()
							.stream()
							.map(TransformTag::toDto)
							.collect(Collectors.toList())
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
		return TransformAccount.toDtoMin(dto, ent);
	}

	/**
	 * Transform Account to AccountDto
	 *
	 * @param dto AccountDto where to to copy the entity
	 * @param ent Account entity to be transformed
	 * @return The transformed dto
	 */
	public static ProfileDto toDtoMin(ProfileDto dto, Account ent) {
		dto = TransformBase.toDto(dto, ent);
		dto.setStatus(ent.getStatus());
		dto.setBio(ent.getBio());
		dto.setPhone(TransformPhone.toDto(ent.getPhone()));
		dto.setBirthday(ent.getBirthday());
		dto.setTypes(new ArrayList<>(ent.getTypes()));
		dto.setName(ent.getUsers().iterator().next().getName());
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
		ProfileDto dto = TransformAccount.toDtoMin(ent);
		dto.setLicenceTypes(new ArrayList<>(ent.getLicenceTypes()));
		if ( ent.getAvailabilityConfig() != null ) {
			dto.setRequireApproval(ent.getAvailabilityConfig().getRequireApproval());
		}
		if ( !ListUtils.isEmpty(ent.getQualifications()) ) {
			dto.setQualifications(
				ent.getQualifications()
					.stream()
					.map(TransformQualification::toDto)
					.collect(Collectors.toList())
			);
		}
		if ( !ListUtils.isEmpty(ent.getLanguages()) ) {
			dto.setLanguages(new ArrayList<>(ent.getLanguages()));
		}
		if ( !ListUtils.isEmpty(ent.getAreaGroups()) ) {
			dto.setAreaGroups(ent.getAreaGroups().stream().map(TransformAreaGroup::toDtoPublic).collect(Collectors.toList()));
		}
		if ( !ListUtils.isEmpty(ent.getFiles()) ) {
			dto.setCv(ent.getFiles()
					.stream()
					.filter(file -> UploadType.CV.equals(file.getUploadType()))
					.findFirst()
					.map(TransformFile::toDto)
					.orElse(null)
			);
			dto.setLicencePhotos(ent.getFiles()
					.stream()
					.filter(file -> UploadType.LICENCE.equals(file.getUploadType()))
					.map(TransformFile::toDto)
					.collect(Collectors.toList())
			);
			dto.setGalleryPhotos(ent.getFiles()
					.stream()
					.filter(file -> UploadType.ACCOUNT.equals(file.getUploadType()))
					.map(TransformFile::toDto)
					.collect(Collectors.toList())
			);
		}
		if ( !ListUtils.isEmpty(ent.getTags()) ) {
			dto.setTags(
				ent.getTags()
					.stream()
					.map(TransformTag::toDto)
					.collect(Collectors.toList())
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
		var entNew = ent;
		entNew.setBio(!StringUtils.isEmpty(dto.getBio()) ? dto.getBio() : ent.getBio());
		entNew.setPhone(TransformPhone.update(dto.getPhone(), ent.getPhone()));
		entNew.setBirthday(dto.getBirthday() != null ? dto.getBirthday() : ent.getBirthday());

		entNew.setUsers(ent.getUsers());
		entNew.setLicenceTypes(!ListUtils.isEmpty(dto.getLicenceTypes()) ? new HashSet<>(dto.getLicenceTypes()) : ent.getLicenceTypes());
		entNew.setTypes(!ListUtils.isEmpty(dto.getTypes()) ? new HashSet<>(dto.getTypes()) : ent.getTypes());
		entNew.setLanguages(!ListUtils.isEmpty(dto.getLanguages()) ? new HashSet<>(dto.getLanguages()) : ent.getLanguages());

		if ( !ListUtils.isEmpty(dto.getQualifications()) ) {
			entNew.setQualifications(
				dto.getQualifications()
					.stream()
					.map(TransformQualification::fromDto)
					.collect(Collectors.toSet())
			);
		}
		else {
			entNew.setQualifications(ent.getQualifications());
		}

		if ( !ListUtils.isEmpty(dto.getAreaGroups()) ) {
			entNew.setAreaGroups(
				dto.getAreaGroups()
					.stream()
					.map(ag -> TransformBase.fromDto(new AreaGroup(), ag))
					.collect(Collectors.toSet())
			);
		}
		else {
			entNew.setAreaGroups(ent.getAreaGroups());
		}

		if ( !ListUtils.isEmpty(dto.getTags()) ) {
			entNew.setTags(
				dto.getTags()
					.stream()
					.map(TransformTag::fromDto)
					.collect(Collectors.toSet())
			);
		}
		else {
			entNew.setTags(ent.getTags());
		}

		return entNew;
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
				.requireApproval(skipper.getAvailabilityConfig().getRequireApproval())
				.offer(offer)
				.build();
	}
}
