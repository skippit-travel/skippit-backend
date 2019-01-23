package com.tnt.skipper;

import com.tnt.skipper.dto.base.BaseModelDto;
import lombok.Data;

import java.io.Serializable;

/**
 *
 * @author TnT
 *
 */
@Data
public class UserDto extends BaseModelDto {

	private String firstName;
	private String lastName;

	/**
	 * Constructor
	 *
	 */
	public UserDto() {}

	/**
	 * Constructor
	 *
	 * @param firstName
	 * @param lastName
	 */
	public UserDto(String firstName, String lastName) {
		this.firstName = firstName;
		this.lastName = lastName;
	}
}
