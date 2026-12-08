package com.skippit.dto.review;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.user.User;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ReviewerResponse(String firstName, String lastName) {
    public static ReviewerResponse from(User user) {
        return new ReviewerResponse(user.getUserDetails().getFirstName(), user.getUserDetails().getLastName());
    }
}
