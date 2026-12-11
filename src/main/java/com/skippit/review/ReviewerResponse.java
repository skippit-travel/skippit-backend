package com.skippit.review;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.user.User;
import com.skippit.user.UserDetails;
import org.springframework.util.StringUtils;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ReviewerResponse(String firstName, String lastName) {
    public static ReviewerResponse from(User user) {
        UserDetails details = user.getUserDetails();
        String lastInitial = StringUtils.hasText(details.getLastName()) ? details.getLastName().strip().charAt(0) + "." : null;
        return new ReviewerResponse(details.getFirstName(), lastInitial);
    }
}
