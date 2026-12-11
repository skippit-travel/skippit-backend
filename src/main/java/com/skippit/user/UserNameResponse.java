package com.skippit.user;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record UserNameResponse(@NotNull Long id, @NotNull String name) {
    public static UserNameResponse from(User user) {
        if (user == null) return null;
        return new UserNameResponse(user.getId(), user.getName());
    }
}
