package com.skippit.security.service;

import com.skippit.security.model.AuthUser;
import com.skippit.security.model.AuthenticationError;
import com.skippit.security.model.AuthenticationResponse;
import com.skippit.user.AuthProvider;
import com.skippit.user.User;
import com.skippit.user.UserService;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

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
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        if ( found.isEmpty() ) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(AuthenticationError.of("social." + provider.name().toLowerCase() + ".user.not.found"));
        }
        AuthUser user = findOrCreateUser(provider, found.get(), roles);
        return authenticationService.generateJWTResponse(request, response, user, List.of("token", "idtoken"));
    }

    private AuthUser findOrCreateUser(AuthProvider provider, Profile profile, List<String> roles) {
        Supplier<AuthUser> findOrCreate = () -> authenticationService.findOrCreateSocialUser(profile.socialId(),
                profile.email(), profile.emailVerified(), profile.firstName(), profile.lastName(), roles, provider);
        try {
            return findOrCreate.get();
        } catch (DataIntegrityViolationException e) {
            if (!isUniqueViolation(e)) {
                throw e;
            }
            // a simultaneous first login registered this social id first; the retry finds that user
            return findOrCreate.get();
        }
    }

    public void link(AuthUser authUser, AuthProvider provider, Optional<Profile> found) {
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

        try {
            userService.updateUserSocialDetails(authUser.getId(), profile.email(), profile.socialId(), provider);
        } catch (DataIntegrityViolationException e) {
            if (!isUniqueViolation(e)) {
                throw e;
            }
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
    }

    private static boolean isUniqueViolation(DataIntegrityViolationException e) {
        return e.getCause() instanceof ConstraintViolationException violation
                && violation.getKind() == ConstraintViolationException.ConstraintKind.UNIQUE;
    }
}
