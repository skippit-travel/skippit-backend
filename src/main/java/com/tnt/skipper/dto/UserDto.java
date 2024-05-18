package com.tnt.skipper.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.dto.file.FileDto;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Data
@SuperBuilder(toBuilder = true)
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class UserDto extends BaseModelDto {
    private String name;
	private String firstName;
	private String lastName;
	private String email;
    private FileDto photo;
	private List<RoleDto> roles;

	/**
	 * Constructor
	 *
	 * @param firstName String
	 * @param lastName String
	 */
	public UserDto(String firstName, String lastName) {
		this.firstName = firstName;
		this.lastName = lastName;
	}
}
