package com.tnt.skipper.transform;

import com.tnt.skipper.dto.account.business.AccountDto;
import com.tnt.skipper.model.account.business.Account;
import com.tnt.skipper.model.account.business.assoc.AccountTypeAssoc;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.utils.ListUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
public class TransformAccount {

	/**
	 * Private constructor to hide the public implicit one
	 */
	private TransformAccount() {}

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
		ent.setPhone(StringUtils.trimWhitespace(dto.getPhone()));
		ent.setBirthday(dto.getBirthday());
		ent.setLegal(TransformLegal.fromDto(dto.getLegal()));
		return ent;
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
		dto.setPhone(ent.getPhone());
		dto.setBirthday(ent.getBirthday());
		if ( !ListUtils.isEmpty(ent.getUsers()) ) {
			User user = ent.getUsers().stream().findFirst().get();
			if ( user.getUserDetails() != null ) {
				dto.setFirstName(user.getUserDetails().getFirstName());
				dto.setLastName(user.getUserDetails().getLastName());
			}
		}
		if ( !ListUtils.isEmpty(ent.getPhotos()) ) {
			dto.setPhotos(ent.getPhotos().stream().map(TransformFile::toDto).collect(Collectors.toList()));
		}
		if ( !ListUtils.isEmpty(ent.getTypeAssocs()) ) {
			dto.setTypes(ent.getTypeAssocs().stream().map(AccountTypeAssoc::getType).collect(Collectors.toList()));
		}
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
		if ( ent.getAvailabilityConfig() != null ) {
			dto.setRequireApproval(ent.getAvailabilityConfig().getRequireApproval());
		}
		if ( !ListUtils.isEmpty(ent.getLicences()) ) {
			dto.setLicences(new ArrayList<>(ent.getLicences()));
		}
		if ( !ListUtils.isEmpty(ent.getLanguages()) ) {
			dto.setLanguages(new ArrayList<>(ent.getLanguages()));
		}
		if ( !ListUtils.isEmpty(ent.getAreaGroups()) ) {
			dto.setAreaGroups(ent.getAreaGroups().stream().map(TransformAreaGroup::toDto).collect(Collectors.toList()));
		}
		if ( !ListUtils.isEmpty(ent.getPhotos()) ) {
			dto.setPhotos(ent.getPhotos().stream().map(TransformFile::toDto).collect(Collectors.toList()));
		}
		return dto;
	}

	/**
	 * Transform Account to AccountDto
	 *
	 * @param dto AccountDto where to to copy the entity
	 * @param ent Account entity to be transformed
	 * @return The transformed dto
	 */
	public static AccountDto setDto(AccountDto dto, Account ent) {
		dto = TransformAccount.toDtoMin(dto, ent);
		dto.setLicences(new ArrayList<>(ent.getLicences()));
		dto.setLanguages(new ArrayList<>(ent.getLanguages()));
		dto.setAreaGroups(ent.getAreaGroups().stream().map(TransformAreaGroup::toDto).collect(Collectors.toList()));
		return dto;
	}

	/**
	 * Transform AccountDto to Account
	 *
	 * @param dto Dto from which to copy
	 * @param ent Entity to which to copy
	 */
	public static void copyFromDto(AccountDto dto, Account ent) {
		if ( !StringUtils.isEmpty(dto.getBio()) ) ent.setBio(dto.getBio());
		if ( !StringUtils.isEmpty(dto.getPhone()) )ent.setPhone(dto.getPhone());
		if ( dto.getBirthday() != null ) ent.setBirthday(dto.getBirthday());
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
		if ( !ListUtils.isEmpty(ent.getUsers()) ) {
			User user = ent.getUsers().stream().findFirst().get();
			if ( user.getUserDetails() != null ) {
				dto.setFirstName(user.getUserDetails().getFirstName());
				dto.setLastName(user.getUserDetails().getLastName());
			}
		}
		if ( !ListUtils.isEmpty(ent.getPhotos()) ) {
			dto.setPhotos(ent.getPhotos().stream().map(TransformFile::toDto).collect(Collectors.toList()));
		}
		if ( !ListUtils.isEmpty(ent.getTypeAssocs()) ) {
			dto.setTypes(ent.getTypeAssocs().stream().map(AccountTypeAssoc::getType).collect(Collectors.toList()));
		}
		return dto;
	}
}
