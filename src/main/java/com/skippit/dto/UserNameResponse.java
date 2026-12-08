package com.skippit.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.user.User;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record UserNameResponse(Long id, String name) {
    public static UserNameResponse from(User user) {
        if (user == null) return null;
        return new UserNameResponse(user.getId(), user.getName());
    }
}
