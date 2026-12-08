package com.skippit.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.user.User;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record UserResponse(Long id, String firstName, String lastName, String email, List<RoleResponse> roles) {
    public static UserResponse from(User user) {
        if (user == null) return null;
        var details = user.getUserDetails();
        return new UserResponse(
                user.getId(),
                details != null ? details.getFirstName() : null,
                details != null ? details.getLastName() : null,
                user.getCredentials().getEmail(),
                user.getRoles() != null ? user.getRoles().stream().map(RoleResponse::from).toList() : null
        );
    }
}
