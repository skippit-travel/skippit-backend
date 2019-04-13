package com.tnt.skipper.transform;

import com.tnt.skipper.dto.SettingsDto;
import com.tnt.skipper.dto.UserDto;
import com.tnt.skipper.model.user.User;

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
		UserDto dto = new UserDto();
		TransformUserDetails.toDto(dto, ent.getUserDetails());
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
