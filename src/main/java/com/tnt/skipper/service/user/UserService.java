package com.tnt.skipper.service.user;

import com.tnt.skipper.model.user.SocialProvider;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.repository.user.UserRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Optional;

/**
 * @author TnT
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
     * Find user by social email or social id
     *
     * @param email Email to search for user
     * @param socialId Social id to search for user
     * @return Found user
     */
    public Optional<User> findSocialUser(String email, String socialId) {
        return getRepo().findByEmailIgnoreCaseOrSocialEmailIgnoreCaseOrSocialId(email, email, socialId);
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

    /**
     * Update social details
     *
     * @param loggedEmail Logged in email
     * @param email Social email
     * @param socialId Social id
     * @param socialProvider Social provider
     * @return The updated user
     */
    public User updateUserSocialDetails(String loggedEmail, String email, String socialId, SocialProvider socialProvider) {
        String searchEmail = !StringUtils.isEmpty(loggedEmail) ? loggedEmail : email;
        return findByEmail(searchEmail)
                .map(u -> {
                    u.setSocialId(socialId);
                    u.setSocialEmail(email);
                    u.setSocialProvider(socialProvider);
                    return save(u);
                })
                .orElse(null);
    }
}
