package com.skippit.transform;

import com.skippit.service.file.storage.MediaUrls;

import com.skippit.dto.RoleResponse;
import com.skippit.dto.SettingsDto;
import com.skippit.dto.UserDto;
import com.skippit.dto.file.ImageDto;
import com.skippit.model.user.User;
import com.skippit.security.model.AuthUser;
import com.skippit.utils.ListUtils;

import java.util.List;
import java.util.stream.Collectors;

public class TransformUser {
    private TransformUser() {}

    public static final String[] TEASER = { "id", "name", "photo" };

    public static User get(Long id) {
        var user = new User();
        user.setId(id);
        return user;
    }

    public static UserDto toDto(User ent) {
        if ( ent == null ) return null;
        UserDto dto = new UserDto();
        dto.setId(ent.getId());
        dto.setEmail(ent.getCredentials().getEmail());
        if ( !ListUtils.isEmpty(ent.getRoles()) ) {
            dto.setRoles(ent.getRoles().stream().map(RoleResponse::from).collect(Collectors.toList()));
        }
        if ( ent.getUserDetails() != null ) {
            dto.setFirstName(ent.getUserDetails().getFirstName());
            dto.setLastName(ent.getUserDetails().getLastName());
        }
        return dto;
    }

    public static UserDto toDtoMin(User user) {
        if ( user == null ) return null;
        return UserDto.builder()
            .id(user.getId())
            .name(user.getName())
            .build();
    }

    public static User authToUser(AuthUser authUser) {
        if ( authUser == null ) return null;
        User user = new User();
        user.setId(authUser.getId());
        return user;
    }

    public static SettingsDto toSettingsDto(User ent) {
        SettingsDto dto = new SettingsDto();
        dto.setEmail(ent.getCredentials().getEmail());
        dto.setFirstName(ent.getUserDetails().getFirstName());
        dto.setLastName(ent.getUserDetails().getLastName());
        dto.setPasswordLastChanged(ent.getPasswordLastChanged());
        return dto;
    }

    public static UserDto toDto(User user, TransformOptions options, MediaUrls mediaUrls) {
        if (user == null) return null;

        ImageDto photo = TransformFile.toImage(
            user.getUserDetails()
                .getPhotos()
                .stream()
                .findFirst()
                .orElse(null)
        , mediaUrls);

        List<RoleResponse> roles = (options.has("roles") && !ListUtils.isEmpty(user.getRoles()))
                ? user.getRoles().stream().map(RoleResponse::from).toList()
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
