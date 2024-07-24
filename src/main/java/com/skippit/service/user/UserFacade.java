package com.skippit.service.user;

import com.skippit.model.role.Role;
import com.skippit.model.user.User;
import com.skippit.model.user.UserDetails;
import com.skippit.service.role.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Optional;

@Service(UserFacade.SPRING_KEY)
public class UserFacade {
    public static final String SPRING_KEY = "com.skippit.service.user.UserFacade";

    private final UserService userService;
    private final RoleService roleService;
    private final UserDetailsService userDetailsService;

    /**
     * Constructor
     *
     * @param userService UserService
     * @param roleService RoleService
     * @param userDetailsService UserDetailsService
     */
    @Autowired
    public UserFacade(UserService userService, RoleService roleService, UserDetailsService userDetailsService) {
        this.userService = userService;
        this.roleService = roleService;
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

    /**
     * Converts a user to a business user by adding the "Business" role to the user's roles.
     *
     * @param userId Long - The ID of the user to convert to a business user
     * @return The updated user object with the "Business" role added.
     */
    public Optional<User> convertToBusiness(Long userId) {
        var user = userService.findOne(userId);
        if (user == null) {
            return Optional.empty();
        }

        if (
            user.getRoles()
                .stream()
                .map(Role::getCode)
                .noneMatch(Role.BUSINESS::equals)
        ) {
            var businessRole = roleService.findOneByCode(Role.BUSINESS);
            user.getRoles().add(businessRole);
            return Optional.of(userService.save(user));
        }
        return Optional.of(user);
    }
}
