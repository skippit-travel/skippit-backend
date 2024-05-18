package com.tnt.skipper.transform;

import com.tnt.skipper.security.model.AuthUser;
import com.tnt.skipper.dto.SettingsDto;
import com.tnt.skipper.dto.UserDto;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.role.Role;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.model.user.UserDetails;
import com.tnt.skipper.utils.ListUtils;

import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
public class TransformUser {

	/**
	 * Private constructor to hide the public implicit one
	 */
	private TransformUser() {}

	public static User get(Long id) {
		var user = new User();
		user.setId(id);
		return user;
	}

	public static User get(Set<Role> roles, String email, String password, UserDetails userDetails) {
		return TransformUser.get(null, roles, email, password, userDetails);
	}

	public static User get(Long id, Set<Role> roles, String email, String password, UserDetails userDetails) {
		var user = new User();
		user.setStatus(Status.ACTIVE);
		user.setId(id);
		user.setRoles(roles);
		user.getCredentials().setEmail(email);
		user.getCredentials().setPassword(password);
		user.setPasswordLastChanged(LocalDate.now());
		user.setUserDetails(userDetails);
		return user;
	}

	/**
	 * Transform UserDto to User
	 *
	 * @param dto The dto to be transformed
	 * @return The transform User
	 */
	public static User fromDto(UserDto dto) {
		User ent = new User();
        ent.setId(dto.getId());
		ent.setUserDetails(TransformUserDetails.fromDto(dto));
		return ent;
	}

	/**
	 * Transform User to UserDto
	 *
	 * @param ent User to be transformed
	 * @return The transformed UserDto
	 */
	public static UserDto toDto(User ent) {
		if ( ent == null ) return null;
		UserDto dto = new UserDto();
		dto.setId(ent.getId());
		dto.setEmail(ent.getCredentials().getEmail());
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
     * Transform User to UserDto
     *
     * @param user User
     * @return UserDto
     */
    public static UserDto toDtoMin(User user) {
        if ( user == null ) return null;
        return UserDto.builder()
            .id(user.getId())
            .name(user.getName())
            .build();
    }

    public static UserDto toDtoTeaser(User user) {
        if ( user == null ) return null;
        return UserDto.builder()
            .id(user.getId())
            .name(user.getName())
            .photo(TransformFile.toDto(
                user.getUserDetails()
                    .getPhotos()
                    .stream()
                    .findFirst()
                    .orElse(null)
            ))
            .build();
    }

	/**
	 * Transform AuthUser to User
	 *
	 * @param authUser The user to be transformed
	 * @return The transformed User
	 */
	public static User authToUser(AuthUser authUser) {
		if ( authUser == null ) return null;
		User user = new User();
		user.setId(authUser.getId());
		return user;
	}

	/**
	 * User to SettingsDto
	 *
	 * @param ent The user to be transformed
	 * @return The transformed SettingsDto
	 */
	public static SettingsDto toSettingsDto(User ent) {
		SettingsDto dto = new SettingsDto();
		dto.setEmail(ent.getCredentials().getEmail());
		dto.setFirstName(ent.getUserDetails().getFirstName());
		dto.setLastName(ent.getUserDetails().getLastName());
		dto.setPasswordLastChanged(ent.getPasswordLastChanged());
		return dto;
	}
}
