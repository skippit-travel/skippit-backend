package com.skippit.security.service;

import com.skippit.security.model.AuthUser;
import com.skippit.security.model.AuthenticationResponse;
import com.skippit.security.model.jwt.IdToken;
import com.skippit.security.model.jwt.JWTToken;
import com.skippit.security.utils.AccessTokenUtils;
import com.skippit.security.utils.AuthenticationConstants;
import com.skippit.user.AuthProvider;
import com.skippit.user.RefreshToken;
import com.skippit.user.RefreshTokenService;
import com.skippit.user.RegisterService;
import com.skippit.user.User;
import com.skippit.user.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.List;

@Service
@Transactional(propagation= Propagation.REQUIRED)
public class AuthenticationService {
    private final UserService userService;
    private final AccessTokenProvider accessTokenProvider;
    private final IdTokenProvider idTokenProvider;
    private final RegisterService registerService;
    private final RefreshTokenService refreshTokenService;

    public AuthenticationService(
            UserService userService,
            AccessTokenProvider accessTokenProvider,
            IdTokenProvider idTokenProvider,
            RegisterService registerService,
            RefreshTokenService refreshTokenService
    ) {
        this.userService = userService;
        this.accessTokenProvider = accessTokenProvider;
        this.idTokenProvider = idTokenProvider;
        this.registerService = registerService;
        this.refreshTokenService = refreshTokenService;
    }

    public ResponseEntity<AuthenticationResponse> nativeWebLogin(Long userId, HttpServletRequest request, HttpServletResponse response) {
        User user = userService.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        AuthUser principal = AuthUser.builder()
                .id(user.getId())
                .username(user.getCredentials().getEmail())
                .password("")
                .authorities(user.getAuthorities())
                .build();
        return generateJWTResponse(request, response, principal, Arrays.asList("token", "idtoken"));
    }

    public AuthUser findOrCreateSocialUser(
            String socialId,
            String email,
            boolean emailVerified,
            String firstName,
            String lastName,
            List<String> roles,
            AuthProvider provider
    ) {
        User user = userService.findBySocial(provider, socialId, emailVerified ? email : null)
            .map(u -> {
                if (u.isNotActive()) {
                    throw new ResponseStatusException(HttpStatus.FORBIDDEN);
                }
                u.setLastLogin(ZonedDateTime.now());
                u.getCredentials().setSocialId(socialId, provider);
                if (email != null) {
                    u.getCredentials().setSocialEmail(email, provider);
                }
                return userService.save(u);
            })
            .orElseGet(() -> registerService.createSocialUser(socialId, email, firstName, lastName, roles, provider));

        return AuthUser.builder()
                .id(user.getId())
                .username(email)
                .password("")
                .authorities(user.getAuthorities())
                .build();
    }

    public ResponseEntity<AuthenticationResponse> generateJWTResponse(HttpServletRequest request, HttpServletResponse response, Authentication authentication, List<String> scopes) {
        return generateJWTResponse(request, response, (AuthUser) authentication.getPrincipal(), scopes);
    }

    public ResponseEntity<AuthenticationResponse> generateJWTResponse(HttpServletRequest request, HttpServletResponse response, AuthUser authUser, List<String> scopes) {
        String jwt = accessTokenProvider.createToken(authUser);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(authUser.getId());
        boolean nativeClient = AccessTokenUtils.isNativeClient(request);
        if (!nativeClient) {
            AccessTokenUtils.createRefreshTokenCookie(refreshToken, response);
        }

        IdToken idToken = scopes.contains("idtoken")
                ? idTokenProvider.createToken(authUser.getId())
                : null;

        JWTToken jwtToken = JWTToken.builder()
                .tokenType(AuthenticationConstants.AUTHORIZATION_BEARER)
                .scope(String.join(" ", scopes))
                .accessToken(jwt)
                .refreshToken(nativeClient ? refreshToken.getToken() : null)
                .idToken(idToken)
                .build();

        return ResponseEntity.ok(jwtToken);
    }
}
