package com.tnt.skipper.transform;

import com.tnt.skipper.dto.account.business.AccountDto;
import com.tnt.skipper.dto.account.business.AccountTeaserDto;
import com.tnt.skipper.dto.account.business.SkipperDto;
import com.tnt.skipper.dto.book.OfferDto;
import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.model.area.AreaGroup;
import com.tnt.skipper.model.file.SkippitFile;
import com.tnt.skipper.model.file.UploadType;
import com.tnt.skipper.service.book.BusinessAccountPricingService;
import com.tnt.skipper.service.book.PricingService;
import com.tnt.skipper.service.book.PricingServiceFactory;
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

	public static AccountTeaserDto toAccountTeaser(Account ent, List<LocalDate> days) {

		PricingService pricingService = PricingServiceFactory.get(BusinessAccountPricingService.class);
		Long eurocents = !days.isEmpty()
				? pricingService.calculate(ent.getAvailabilityConfig().getAvailabilities(), days)
				: null;

		return AccountTeaserDto.builder()
				.id(ent.getId())
				.name(ent.getUsers().iterator().next().getName())
				.types(new ArrayList<>(ent.getTypes()))
				.profilePhoto(
					ent.getFiles()
						.stream()
						.filter(photo -> UploadType.PROFILE.equals(photo.getUploadType()))
						.findFirst()
						.map(TransformFile::toDto)
						.orElse(null)
				)
				.offer(new OfferDto(eurocents))
				.build();
	}

	/**
	 * Transform AccountDto to Account
	 *
	 * @param dto Dto to be transformed
	 * @return The transformed BusinessAccount
	 */
	public static Account fromDto(AccountDto dto) {
		if ( dto == null ) return null;
		Account ent = new Account();
		ent = TransformBase.fromDto(ent, dto);
		ent.setBio(StringUtils.trimWhitespace(dto.getBio()));
		ent.setPhone(TransformPhone.fromDto(dto.getPhone()));
		ent.setBirthday(dto.getBirthday());
		ent.setLegal(TransformLegal.fromDto(dto.getLegal()));
		ent.setTags(dto.getTags()
			.stream()
			.map(TransformTag::fromDto)
			.collect(Collectors.toSet())
		);
		return ent;
	}

	/**
	 * Transform Account to SkipperDto
	 *
	 * @param ent Account entity to be transformed
	 * @return The transformed SkipperDto
	 */
	public static SkipperDto toSkipper(Account ent) {
		return SkipperDto
				.builder()
				.id(ent.getId())
				.insertedAt(ent.getInsertedAt())
				.name(ent.getUsers().iterator().next().getName())
				.bio(ent.getBio())
				.types(List.copyOf(ent.getTypes()))
				.languages(List.copyOf(ent.getLanguages()))
				.requireApproval(ent.getAvailabilityConfig().getRequireApproval())
				.photos(
					ent.getFiles()
						.stream()
						.filter(file -> SkippitFile.getImagesTypes().contains(file.getContentType()))
						.map(TransformFile::toDto)
						.collect(Collectors.toList())
				)
				.documents(
					ent.getFiles()
						.stream()
						.filter(file -> SkippitFile.getDocumentTypes().contains(file.getContentType()))
						.map(TransformFile::toDto)
						.collect(Collectors.toList())
				)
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
				.build();
	}

	/**
	 * Transform Account to AccountDto
	 *
	 * @param ent Account entity to be transformed
	 * @return The transformed dto
	 */
	public static AccountDto toDtoMin(Account ent) {
		AccountDto dto = new AccountDto();
		return TransformAccount.toDtoMin(dto, ent);
	}

	/**
	 * Transform Account to AccountDto
	 *
	 * @param dto AccountDto where to to copy the entity
	 * @param ent Account entity to be transformed
	 * @return The transformed dto
	 */
	public static AccountDto toDtoMin(AccountDto dto, Account ent) {
		dto = TransformBase.toDto(dto, ent);
		dto.setStatus(ent.getStatus());
		dto.setBio(ent.getBio());
		dto.setPhone(TransformPhone.toDto(ent.getPhone()));
		dto.setBirthday(ent.getBirthday());
		dto.setTypes(new ArrayList<>(ent.getTypes()));
		dto.setFirstName(ent.getUsers().iterator().next().getName());
		return dto;
	}

	/**
	 * Transform Account to AccountDto
	 *
	 * @param ent Account entity to be transformed
	 * @return The transformed dto
	 */
	public static AccountDto toDto(Account ent) {
		if ( ent == null ) return null;
		AccountDto dto = TransformAccount.toDtoMin(ent);
		dto.setLegal(TransformLegal.toDto(ent.getLegal()));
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
			dto.setPhotos(
				ent.getFiles()
					.stream()
					.filter(file -> SkippitFile.getImagesTypes().contains(file.getContentType()))
					.map(TransformFile::toDto)
					.collect(Collectors.toList())
			);
			dto.setDocuments(
				ent.getFiles()
					.stream()
					.filter(file -> SkippitFile.getDocumentTypes().contains(file.getContentType()))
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
	public static Account copyFromDto(AccountDto dto, Account ent) {
		Account entNew = ent;
		entNew.setId(ent.getId());
		entNew.setBio(!StringUtils.isEmpty(dto.getBio()) ? dto.getBio() : ent.getBio());
		entNew.setPhone(TransformPhone.update(dto.getPhone(), ent.getPhone()));
		entNew.setBirthday(dto.getBirthday() != null ? dto.getBirthday() : ent.getBirthday());
		entNew.setLegal(dto.getLegal() != null ? TransformLegal.copyFromDto(dto.getLegal(), ent.getLegal()) : ent.getLegal());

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
	 * Transform Account to AccountDto
	 *
	 * @param ent Account entity to be transformed
	 * @return The transformed dto
	 */
	public static AccountDto toBookOverviewDto(Account ent) {
		AccountDto dto = new AccountDto();
		dto.setRequireApproval(ent.getAvailabilityConfig().getRequireApproval());
		dto.setTypes(new ArrayList<>(ent.getTypes()));

		if ( !ListUtils.isEmpty(ent.getFiles()) ) {
			dto.setPhotos(
					ent.getFiles()
							.stream()
							.filter(file -> SkippitFile.getImagesTypes().contains(file.getContentType()))
							.map(TransformFile::toDto)
							.collect(Collectors.toList())
			);
		}

		return dto;
	}
}
