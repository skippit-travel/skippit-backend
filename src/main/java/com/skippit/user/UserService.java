package com.skippit.user;

import com.skippit.common.AbstractService;
import com.skippit.storage.ImageResponse;
import com.skippit.storage.MediaUrls;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class UserService extends AbstractService<User, UserRepository> {
    private final MediaUrls mediaUrls;

    public UserService(UserRepository repo, MediaUrls mediaUrls) {
        super(repo);
        this.mediaUrls = mediaUrls;
    }

    public List<User> findAllAdmins() {
        return repo.findAllActiveByRole(Role.ADMIN);
    }

    public Optional<User> findLockedById(Long id) {
        return repo.findLockedById(id);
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

    public Optional<Locale> findLocaleByContactEmail(String email) {
        List<Locale> locales = repo.findLocalesByContactEmail(email.toLowerCase());
        return locales.isEmpty() ? Optional.empty() : Optional.ofNullable(locales.getFirst());
    }

    public void updateLocale(Long id, Locale locale) {
        findById(id).ifPresent(user -> user.setLocale(locale));
    }

    public Optional<User> findBySocial(AuthProvider provider, String socialId, String verifiedEmail) {
        Optional<User> bySocialId = switch (provider) {
            case GOOGLE -> repo.findByCredentialsGoogleId(socialId);
            case FACEBOOK -> repo.findByCredentialsFacebookId(socialId);
            case TWITTER -> repo.findByCredentialsTwitterId(socialId);
            case APPLE -> repo.findByCredentialsAppleId(socialId);
            case NATIVE -> throw new IllegalArgumentException("Not a social provider: " + provider);
        };
        if (bySocialId.isPresent() || verifiedEmail == null) {
            return bySocialId;
        }
        return repo.findAllByConfirmedEmail(verifiedEmail.toLowerCase()).stream().findFirst();
    }

    public User findByConfirmationToken(String token) {
        return repo.findByConfirmationToken(token);
    }

    public Optional<User> findByForgotPasswordToken(String forgotPasswordToken) {
        return repo.findByForgotPasswordToken(forgotPasswordToken);
    }

    public void updateUserSocialDetails(Long userId, String email, String socialId, AuthProvider provider) {
        findById(userId).ifPresent(u -> {
            u.getCredentials().setSocialId(socialId, provider);
            u.getCredentials().setSocialEmail(email, provider);
            save(u);
        });
    }
}
