package com.tnt.skipper.transform;

import com.tnt.skipper.dto.UserDto;
import com.tnt.skipper.model.user.UserDetails;

/**
 *
 * @author TnT
 *
 */
public class TransformUserDetails {

	/**
	 *
	 * @param dto
	 * @return
	 */
	public static UserDetails fromDto(UserDto dto) {
		UserDetails ent = new UserDetails();
		ent.setFirstName(dto.getFirstName());
		ent.setLastName(dto.getLastName());
		return ent;
	}

	/**
	 *
	 * @param dto
	 * @param ent
	 */
	public static void toDto(UserDto dto, UserDetails ent) {
		dto.setFirstName(ent.getFirstName());
		dto.setLastName(ent.getLastName());
	}
}
