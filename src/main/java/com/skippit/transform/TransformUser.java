package com.skippit.transform;

import com.skippit.service.file.storage.MediaUrls;

import com.skippit.dto.RoleDto;
import com.skippit.dto.SettingsDto;
import com.skippit.dto.UserDto;
import com.skippit.dto.file.ImageDto;
import com.skippit.model.base.Status;
import com.skippit.model.role.Role;
import com.skippit.model.user.User;
import com.skippit.model.user.UserDetails;
import com.skippit.security.model.AuthUser;
import com.skippit.utils.ListUtils;

import java.time.LocalDate;
import java.util.List;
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

    public static final String[] TEASER = { "id", "name", "photo" };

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

    /**
     * Transform User to UserDto based on the given TransformOptions.
     *
     * @param user User
     * @param options TransformOptions
     * @return UserDto
     */
    public static UserDto toDto(User user, TransformOptions options, MediaUrls mediaUrls) {
        if (user == null) return null;

        ImageDto photo = TransformFile.toImage(
            user.getUserDetails()
                .getPhotos()
                .stream()
                .findFirst()
                .orElse(null)
        , mediaUrls);

        List<RoleDto> roles = (options.has("roles") && !ListUtils.isEmpty(user.getRoles()))
                ? user.getRoles().stream().map(TransformRole::toDto).toList()
                : null;

        return UserDto.builder()
                .id(options.has("id") ? user.getId() : null)
                .name(options.has("name") ? user.getName() : null)
                .firstName(options.has("firstName") ? user.getUserDetails().getFirstName() : null)
                .lastName(options.has("lastName") ? user.getUserDetails().getLastName() : null)
                .email(options.has("email") ? user.getCredentials().getEmail() : null)
                .photo(options.has("photo") ? photo : null)
                .roles(roles)
                .build();
    }
}
