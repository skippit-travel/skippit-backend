package com.skippit.security.service;

import com.skippit.security.model.jwt.IdToken;
import com.skippit.model.user.AuthProvider;
import com.skippit.model.user.RefreshToken;
import com.skippit.model.user.User;
import com.skippit.security.model.AuthUser;
import com.skippit.security.model.AuthenticationResponse;
import com.skippit.security.model.jwt.JWTToken;
import com.skippit.security.model.jwt.TokenProvider;
import com.skippit.security.utils.AccessTokenUtils;
import com.skippit.security.utils.AuthenticationConstants;
import com.skippit.service.register.RegisterService;
import com.skippit.service.user.RefreshTokenService;
import com.skippit.service.user.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpServletResponse;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.List;

@Service
@Transactional(propagation= Propagation.REQUIRED)
public class AuthenticationService {
    private final UserService userService;
    private final TokenProvider tokenProvider;
    private final IdTokenProvider idTokenProvider;
    private final RegisterService registerService;
    private final RefreshTokenService refreshTokenService;

    public AuthenticationService(
            UserService userService,
            TokenProvider tokenProvider,
            IdTokenProvider idTokenProvider,
            RegisterService registerService,
            RefreshTokenService refreshTokenService
    ) {
        this.userService = userService;
        this.tokenProvider = tokenProvider;
        this.idTokenProvider = idTokenProvider;
        this.registerService = registerService;
        this.refreshTokenService = refreshTokenService;
    }

    public ResponseEntity<AuthenticationResponse> nativeWebLogin(Long userId, HttpServletResponse response) {
        User user = userService.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        AuthUser principal = AuthUser.builder()
                .id(user.getId())
                .username(user.getCredentials().getEmail())
                .password("")
                .authorities(user.getAuthorities())
                .build();

        Authentication authentication = new UsernamePasswordAuthenticationToken(principal, "", user.getAuthorities());
        return generateJWTResponse(response, authentication, Arrays.asList("token", "idtoken"));
    }

    public ResponseEntity<AuthenticationResponse> socialLogin(
            String socialId,
            String email,
            boolean emailVerified,
            String firstName,
            String lastName,
            List<String> roles,
            AuthProvider provider,
            HttpServletResponse response
    ) {
        User user = userService.findBySocial(provider, socialId, emailVerified ? email : null)
            .map(u -> {
                u.setLastLogin(ZonedDateTime.now());
                u.getCredentials().setSocialId(socialId, provider);
                if (email != null) {
                    u.getCredentials().setSocialEmail(email, provider);
                }
                return userService.save(u);
            })
            .orElseGet(() -> registerService.createSocialUser(socialId, email, firstName, lastName, roles, provider));

        Authentication authentication = tokenProvider.getAuthentication(user.getId(), email, user.getAuthorities());
        return generateJWTResponse(response, authentication, Arrays.asList("token", "idtoken"));
    }

    public ResponseEntity<AuthenticationResponse> generateJWTResponse(HttpServletResponse response, Authentication authentication, List<String> scopes) {
        String jwt = tokenProvider.createToken(authentication, false);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(((AuthUser) authentication.getPrincipal()).getId());
        AccessTokenUtils.createRefreshTokenCookie(refreshToken, response);

        IdToken idToken = scopes.contains("idtoken")
                ? idTokenProvider.createToken(((AuthUser) authentication.getPrincipal()).getId())
                : null;

        JWTToken jwtToken = JWTToken.builder()
                .tokenType(AuthenticationConstants.AUTHORIZATION_BEARER)
                .scope(String.join(" ", scopes))
                .accessToken(jwt)
                .idToken(idToken)
                .build();

        return ResponseEntity.ok(jwtToken);
    }

    public ResponseEntity<AuthenticationResponse> generateJWTResponse(HttpServletResponse response, AuthUser authUser, List<String> scopes) {
        Authentication authentication = tokenProvider.getAuthentication(authUser.getId(), authUser.getUsername(), authUser.getAuthorities());
        return generateJWTResponse(response, authentication, scopes);
    }
}
