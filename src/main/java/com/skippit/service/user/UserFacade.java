package com.skippit.service.user;

import com.skippit.model.role.Role;
import com.skippit.model.user.User;
import com.skippit.model.user.UserDetails;
import com.skippit.service.role.RoleService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Service
public class UserFacade {
    private final UserService userService;
    private final RoleService roleService;
    private final UserDetailsService userDetailsService;

    public UserFacade(UserService userService, RoleService roleService, UserDetailsService userDetailsService) {
        this.userService = userService;
        this.roleService = roleService;
        this.userDetailsService = userDetailsService;
    }

    public User getUser(Long id) {
        return userService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @Transactional
    public User updateName(Long user, String firstName, String lastName) {
        User userDb = userService.findById(user)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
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

    public Optional<User> convertToBusiness(Long userId) {
        return userService.findById(userId).map(user -> {
            if (
                user.getRoles()
                    .stream()
                    .map(Role::getCode)
                    .noneMatch(Role.BUSINESS::equals)
            ) {
                var businessRole = roleService.findOneByCode(Role.BUSINESS);
                user.getRoles().add(businessRole);
                return userService.save(user);
            }
            return user;
        });
    }
}
