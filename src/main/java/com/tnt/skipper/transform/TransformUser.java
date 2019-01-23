package com.tnt.skipper.transform;

import com.tnt.skipper.UserDto;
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
}
