package com.tnt.skipper.service.register;

import com.tnt.skipper.dto.register.RegisterDto;
import com.tnt.skipper.model.Status;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.user.UserService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    /**
     * Constructor
     *
     * @param userService
     * @param bCryptPasswordEncoder
     */
    public RegisterService(UserService userService, BCryptPasswordEncoder bCryptPasswordEncoder) {
        this.userService = userService;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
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

        // Create new user
        User user = new User();
        user.setStatus(Status.PENDING); // Make status PENDING until user confirms his account
        user.setEmail(dto.getEmail());
        user.setPassword(bCryptPasswordEncoder.encode(dto.getPassword()));
        user.setConfirmationToken(UUID.randomUUID().toString()); // Generate random 36-character string token for confirmation link
        user = userService.save(user);

//        // Add role to the new user
//        userService.addRole(user, regDto.getRole());

        return user;
    }
}
