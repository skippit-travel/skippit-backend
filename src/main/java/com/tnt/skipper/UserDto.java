package com.tnt.skipper;

import java.io.Serializable;

/**
 *
 * @author TnT
 *
 */
public class UserDto implements Serializable {
	private static final long serialVersionUID = 1L;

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

	private String firstName;

	private String lastName;

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}
}
