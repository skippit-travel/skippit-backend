package com.skippit.security.service;

import com.skippit.model.user.AuthProvider;
import com.skippit.model.user.User;
import com.skippit.security.model.AuthUser;
import com.skippit.security.model.AuthenticationError;
import com.skippit.security.model.AuthenticationResponse;
import com.skippit.service.user.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Optional;

@Service
public class SocialAuthService {
    private final UserService userService;
    private final AuthenticationService authenticationService;

    public SocialAuthService(UserService userService, AuthenticationService authenticationService) {
        this.userService = userService;
        this.authenticationService = authenticationService;
    }

    public record Profile(String socialId, String email, boolean emailVerified, String firstName, String lastName) {}

    public ResponseEntity<AuthenticationResponse> login(
            AuthProvider provider,
            Optional<Profile> found,
            List<String> roles,
            HttpServletResponse response
    ) {
        if ( found.isEmpty() ) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(AuthenticationError.of("social." + provider.name().toLowerCase() + ".user.not.found"));
        }
        Profile profile = found.get();
        return authenticationService.socialLogin(profile.socialId(), profile.email(), profile.emailVerified(),
                profile.firstName(), profile.lastName(), roles, provider, response);
    }

    public User link(AuthUser authUser, AuthProvider provider, Optional<Profile> found) {
        Profile profile = found.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        String verifiedEmail = profile.emailVerified() ? profile.email() : null;

        boolean hasConflict = userService
                .findBySocial(provider, profile.socialId(), verifiedEmail)
                .map(User::getId)
                .filter(id -> !id.equals(authUser.getId()))
                .isPresent();

        if ( hasConflict ) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }

        return userService.updateUserSocialDetails(authUser.getUsername(), profile.email(), profile.socialId(), provider);
    }
}
