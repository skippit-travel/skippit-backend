package com.tnt.skipper.service.register;

import com.tnt.skipper.dto.register.RegisterDto;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.role.Role;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.model.user.UserDetails;
import com.tnt.skipper.service.role.RoleService;
import com.tnt.skipper.service.user.UserDetailsService;
import com.tnt.skipper.service.user.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Collections;
import java.util.HashSet;
import java.util.UUID;

/**
 *
 * @author TnT
 *
 */
@Transactional
@Service(value = RegisterService.SPRING_KEY)
public class RegisterService {
    public static final String SPRING_KEY = "com.tnt.skipper.service.register.RegisterService";

    private final RoleService roleService;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final UserDetailsService userDetailsService;

    /**
     * Constructor
     *
     * @param roleService RoleService
     * @param userService UserService
     * @param passwordEncoder PasswordEncoder
     * @param userDetailsService UserDetailsService
     */
    public RegisterService(
            RoleService roleService,
            UserService userService,
            PasswordEncoder passwordEncoder,
            UserDetailsService userDetailsService
    ) {
        this.roleService = roleService;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.userDetailsService = userDetailsService;
    }

    /**
     * Create User from native register flow
     * 1. Create User and UserDetails
     * 2. Add User role
     * 3. Add the user to ArangoDB
     *
     * @param dto Dto from which to create user
     * @return The newly created user
     */
    public User createNativeUser(RegisterDto dto) {
        Role role = roleService.findOneByCode(dto.getRole());

        // Create user details for new user
        UserDetails userDetails = new UserDetails();
        userDetails.setFirstName(dto.getFirstName());
        userDetails.setLastName(dto.getLastName());
        userDetails = userDetailsService.save(userDetails);

        // Create new user
        User user = new User();
        user.setRoles(new HashSet<>(Collections.singletonList(role)));
        user.setUserDetails(userDetails);
        user.setStatus(Status.PENDING); // Make status PENDING until user confirms his account
        user.setEmail(dto.getEmail().toLowerCase());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setPasswordLastChanged(LocalDate.now(ZoneId.of("UTC")));
        user.setConfirmationToken(UUID.randomUUID().toString()); // Generate random 36-character string token for confirmation link
        user = userService.save(user);

        return user;
    }
}