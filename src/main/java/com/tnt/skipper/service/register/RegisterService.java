package com.tnt.skipper.service.register;

import com.tnt.skipper.dto.register.RegisterDto;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.model.user.UserDetails;
import com.tnt.skipper.service.user.UserDetailsService;
import com.tnt.skipper.service.user.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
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

    private UserService userService;
    private PasswordEncoder passwordEncoder;
    private UserDetailsService userDetailsService;

    /**
     * Constructor
     *
     * @param userService
     * @param passwordEncoder
     */
    public RegisterService(UserService userService, PasswordEncoder passwordEncoder, UserDetailsService userDetailsService) {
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
     * @param dto
     * @return
     */
    public User createNativeUser(RegisterDto dto) {

        // Create user details for new user
        UserDetails userDetails = new UserDetails();
        userDetails.setFirstName(dto.getFirstName());
        userDetails.setLastName(dto.getLastName());
        userDetails = userDetailsService.save(userDetails);

        // Create new user
        User user = new User();
        user.setUserDetails(userDetails);
        user.setStatus(Status.PENDING); // Make status PENDING until user confirms his account
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setPasswordLastChanged(LocalDate.now(ZoneId.of("UTC")));
        user.setConfirmationToken(UUID.randomUUID().toString()); // Generate random 36-character string token for confirmation link
        user = userService.save(user);

        // Add role to the new user
        userService.addRole(user, dto.getRole());

        return user;
    }
}