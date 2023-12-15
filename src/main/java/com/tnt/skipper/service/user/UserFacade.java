package com.tnt.skipper.service.user;

import com.tnt.skipper.model.user.User;
import com.tnt.skipper.model.user.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service(UserFacade.SPRING_KEY)
public class UserFacade {
    public static final String SPRING_KEY = "com.tnt.skipper.service.user.UserFacade";

    private final UserService userService;
    private final UserDetailsService userDetailsService;

    public UserFacade(UserService userService, UserDetailsService userDetailsService) {
        this.userService = userService;
        this.userDetailsService = userDetailsService;
    }

    public User getUser(Long id) {
        return userService.findOne(id);
    }

    public User updateName(Long user, String firstName, String lastName) {
        User userDb = userService.findOne(user);
        UserDetails userDetails = userDb.getUserDetails();

        boolean didUpdate = false;
        if (StringUtils.hasText(firstName) && !firstName.equals(userDetails.getFirstName())) {
            userDetails.setFirstName(firstName);
            didUpdate = true;
        }
        if (StringUtils.hasText(lastName) && !lastName.equals(userDetails.getLastName())) {
            userDetails.setLastName(lastName);
            didUpdate = true;
        }

        if (!didUpdate) return userDb;

        userDetails = userDetailsService.save(userDetails);
        userDb.setUserDetails(userDetails);

        return userDb;
    }
}
