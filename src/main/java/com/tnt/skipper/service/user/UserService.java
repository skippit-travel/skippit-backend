package com.tnt.skipper.service.user;

import com.tnt.skipper.model.user.User;
import com.tnt.skipper.repository.user.UserRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 *
 * @author TnT
 *
 */
@Service(UserService.SPRING_KEY)
public class UserService extends AbstractService<User, UserRepository> {
    public static final String SPRING_KEY = "com.tnt.skipper.service.user.UserService";

    /**
     * Constructor
     *
     * @param repo UserRepository
     */
    @Autowired
    public UserService(UserRepository repo) {
        super(repo);
    }

    /**
     * Find user by email
     *
     * @param email Email for which to find user
     * @return The found user
     */
    public Optional<User> findByEmail(String email) {
        return getRepo().findByEmailIgnoreCase(email);
    }

    /**
     * Find user by confirmation token
     *
     * @param token Token for which to find user
     * @return The found user
     */
    public User findByConfirmationToken(String token) {
        return getRepo().findByConfirmationToken(token);
    }

    /**
     * Find user by forgot password token
     *
     * @param forgotPasswordToken Forgot password token
     * @return The found user
     */
    public Optional<User> findByForgotPasswordToken(String forgotPasswordToken) {
        return getRepo().findByForgotPasswordToken(forgotPasswordToken);
    }
}
