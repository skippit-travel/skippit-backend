package com.tnt.skipper.transform;

import com.tnt.skipper.dto.SettingsDto;
import com.tnt.skipper.dto.UserDto;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.utils.ListUtils;

import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
public class TransformUser {

	/**
	 *
	 * @param dto
	 * @return
	 */
	public static User fromDto(UserDto dto) {
		User ent = new User();
		TransformBase.fromDto(ent, dto);
		ent.setUserDetails(TransformUserDetails.fromDto(dto));
		return ent;
	}

	/**
	 *
	 * @param ent
	 * @return
	 */
	public static UserDto toDto(User ent) {
		if ( ent == null ) return null;
		UserDto dto = new UserDto();
		dto.setId(ent.getId());
		dto.setEmail(ent.getEmail());
		if ( !ListUtils.isEmpty(ent.getRoles()) ) {
			dto.setRoles(ent.getRoles().stream().map(TransformRole::toDto).collect(Collectors.toList()));
		}
		if ( ent.getUserDetails() != null ) {
			dto.setFirstName(ent.getUserDetails().getFirstName());
			dto.setLastName(ent.getUserDetails().getLastName());
		}
		return dto;
	}

	/**
	 *
	 * @param ent
	 * @return
	 */
	public static SettingsDto settingsToDto(User ent) {
		SettingsDto dto = new SettingsDto();
		dto.setEmail(ent.getEmail());
		dto.setFirstName(ent.getUserDetails().getFirstName());
		dto.setLastName(ent.getUserDetails().getLastName());
		dto.setPasswordLastChanged(ent.getPasswordLastChanged());
		return dto;
	}
}
