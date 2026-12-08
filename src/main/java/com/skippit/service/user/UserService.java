package com.skippit.service.user;

import com.skippit.model.user.AuthProvider;
import com.skippit.model.user.User;
import com.skippit.repository.user.UserRepository;
import com.skippit.service.AbstractService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Optional;

@Service
public class UserService extends AbstractService<User, UserRepository> {
    public UserService(UserRepository repo) {
        super(repo);
    }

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

    public User findByConfirmationToken(String token) {
        return getRepo().findByConfirmationToken(token);
    }

    public Optional<User> findByForgotPasswordToken(String forgotPasswordToken) {
        return getRepo().findByForgotPasswordToken(forgotPasswordToken);
    }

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
