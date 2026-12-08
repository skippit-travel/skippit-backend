package com.skippit.service.user;

import com.skippit.dto.SettingsResponse;
import com.skippit.dto.UserResponse;
import com.skippit.dto.file.ImageResponse;
import com.skippit.model.user.AuthProvider;
import com.skippit.model.user.User;
import com.skippit.repository.user.UserRepository;
import com.skippit.service.AbstractService;
import com.skippit.service.file.storage.MediaUrls;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;

@Service
public class UserService extends AbstractService<User, UserRepository> {
    private final MediaUrls mediaUrls;

    public UserService(UserRepository repo, MediaUrls mediaUrls) {
        super(repo);
        this.mediaUrls = mediaUrls;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> findAllResponses() {
        return repo.findAll()
                .stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<SettingsResponse> findSettings(Long userId) {
        return findById(userId).map(SettingsResponse::from);
    }

    @Transactional(readOnly = true)
    public Optional<ImageResponse> findPhoto(Long userId) {
        return findById(userId).map(user -> user.getUserDetails().getPhotos()
                .stream()
                .findFirst()
                .map(photo -> ImageResponse.from(photo, mediaUrls))
                .orElseGet(ImageResponse::empty));
    }

    public Optional<User> findByEmail(String email) {
        return repo.findByCredentialsEmailIgnoreCase(email);
    }

    public Optional<User> findBySocial(AuthProvider provider, String socialId, String verifiedEmail) {
        Optional<User> bySocialId = switch (provider) {
            case GOOGLE -> repo.findByCredentialsGoogleId(socialId);
            case FACEBOOK -> repo.findByCredentialsFacebookId(socialId);
            case TWITTER -> repo.findByCredentialsTwitterId(socialId);
            case NATIVE -> throw new IllegalArgumentException("Not a social provider: " + provider);
        };
        if (bySocialId.isPresent() || verifiedEmail == null) {
            return bySocialId;
        }
        return repo.findAllByAnyEmail(verifiedEmail.toLowerCase()).stream().findFirst();
    }

    public User findByConfirmationToken(String token) {
        return repo.findByConfirmationToken(token);
    }

    public Optional<User> findByForgotPasswordToken(String forgotPasswordToken) {
        return repo.findByForgotPasswordToken(forgotPasswordToken);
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
