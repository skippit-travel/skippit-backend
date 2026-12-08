package com.skippit.user;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record UserNameResponse(Long id, String name) {
    public static UserNameResponse from(User user) {
        if (user == null) return null;
        return new UserNameResponse(user.getId(), user.getName());
    }
}
