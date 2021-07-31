package com.tnt.skipper.transform;

import com.tnt.skipper.dto.UserDto;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.user.UserDetails;

/**
 *
 * @author TnT
 *
 */
public class TransformUserDetails {

	/**
	 * Private constructor to hide the public implicit one
	 */
	private TransformUserDetails() {}

	public static UserDetails get(String firstName, String lastName) {
		return TransformUserDetails.get(null, firstName, lastName);
	}

	public static UserDetails get(Long id, String firstName, String lastName) {
		var details = new UserDetails();
		details.setStatus(Status.ACTIVE);
		details.setId(id);
		details.setFirstName(firstName);
		details.setLastName(lastName);
		return details;
	}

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
