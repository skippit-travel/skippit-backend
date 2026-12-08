package com.skippit.service.user;

import com.skippit.model.user.AuthProvider;
import com.skippit.model.user.User;
import com.skippit.repository.user.UserRepository;
import com.skippit.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Optional;

/**
 * @author TnT
 */
@Service(UserService.SPRING_KEY)
public class UserService extends AbstractService<User, UserRepository> {
    public static final String SPRING_KEY = "com.skippit.service.user.UserService";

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
        return getRepo().findByCredentialsEmailIgnoreCase(email);
    }

    public Optional<User> findBySocial(AuthProvider provider, String socialId, String verifiedEmail) {
        Optional<User> bySocialId = switch (provider) {
            case GOOGLE -> getRepo().findByCredentialsGoogleId(socialId);
            case FACEBOOK -> getRepo().findByCredentialsFacebookId(socialId);
            case TWITTER -> getRepo().findByCredentialsTwitterId(socialId);
            case NATIVE -> throw new IllegalArgumentException("Not a social provider: " + provider);
        };
        if (bySocialId.isPresent() || verifiedEmail == null) {
            return bySocialId;
        }
        return getRepo().findAllByAnyEmail(verifiedEmail.toLowerCase()).stream().findFirst();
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
     * @param provider Social provider
     * @return The updated user
     */
    public User updateUserSocialDetails(String loggedEmail, String email, String socialId, AuthProvider provider) {
        String searchEmail = !StringUtils.isEmpty(loggedEmail) ? loggedEmail : email;
        return findByEmail(searchEmail)
                .map(u -> {
                    u.getCredentials().setSocialId(socialId, provider);
                    u.getCredentials().setSocialEmail(email, provider);
                    return save(u);
                })
                .orElse(null);
    }
}
