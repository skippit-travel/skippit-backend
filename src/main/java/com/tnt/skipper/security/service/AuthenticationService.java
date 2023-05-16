package com.tnt.skipper.security.service;

import com.tnt.skipper.security.model.jwt.IdToken;
import com.tnt.skipper.model.user.AuthProvider;
import com.tnt.skipper.model.user.RefreshToken;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.security.model.AuthUser;
import com.tnt.skipper.security.model.AuthenticationResponse;
import com.tnt.skipper.security.model.jwt.JWTToken;
import com.tnt.skipper.security.model.jwt.TokenProvider;
import com.tnt.skipper.security.utils.AccessTokenUtils;
import com.tnt.skipper.security.utils.AuthenticationConstants;
import com.tnt.skipper.service.register.RegisterService;
import com.tnt.skipper.service.user.RefreshTokenService;
import com.tnt.skipper.service.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.HttpServletResponse;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Service(AuthenticationService.SPRING_KEY)
@Transactional(propagation= Propagation.REQUIRED)
public class AuthenticationService {
    public static final String SPRING_KEY = "com.tnt.skipper.security.LoginService";

    private final UserService userService;
    private final TokenProvider tokenProvider;
    private final IdTokenProvider idTokenProvider;
    private final RegisterService registerService;
    private final RefreshTokenService refreshTokenService;

    /**
     * Constructor
     *
     * @param userService UserService
     * @param tokenProvider TokenProvider
     * @param idTokenProvider IdTokenProvider
     * @param registerService RegisterService
     * @param refreshTokenService RefreshTokenService
     */
    @Autowired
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

    /**
     *
     * @param user Logged in user
     * @return The response
     */
    public ResponseEntity<AuthenticationResponse> nativeWebLogin(User user, HttpServletResponse response) {

        AuthUser principal = AuthUser.builder()
                .id(user.getId())
                .username(user.getCredentials().getEmail())
                .password("")
                .authorities(user.getAuthorities())
                .build();

        Authentication authentication = new UsernamePasswordAuthenticationToken(principal, "", user.getAuthorities());
        return generateJWTResponse(response, authentication, Arrays.asList("token", "idtoken"));
    }

    /**
     * Login action with Social Login
     *
     * @param socialId social media id
     * @param email user email
     * @param firstName user first name
     * @param lastName user last name
     * @param roles roles on skippit
     * @param provider the social provide via which the login is done
     * @param response the http response where to set the refresh token cookie
     * @return The created JWT token
     */
    public ResponseEntity<AuthenticationResponse> socialLogin(
            String socialId,
            String email,
            String firstName,
            String lastName,
            List<String> roles,
            AuthProvider provider,
            HttpServletResponse response
    ) {
        // Try to find user on database
        User user = userService.findBySocial(socialId, email)
            .map(u -> { // If user exists add social data and save
                u.setLastLogin(ZonedDateTime.now());
                u.getCredentials().setSocialId(socialId, provider); // set this in case found user was native login
                u.getCredentials().setSocialEmail(email, provider); // set this in case found user was native login
                return userService.save(u);
            })
            // if it's the first time the user is signing in from Social Media, create native user object
            .orElseGet(() -> registerService.createSocialUser(socialId, email, firstName, lastName, roles, provider));

        Authentication authentication = tokenProvider.getAuthentication(user.getId(), email, user.getAuthorities());
        return generateJWTResponse(response, authentication, Arrays.asList("token", "idtoken"));
    }

    /**
     * Generate ResponseEntity containing:
     * 1. JWTToken
     * 2. Sets refresh token cookie to response
     *
     * @param response HttpServletResponse
     * @param authentication Authentication
     * @param scopes List<String>
     * @return ResponseEntity<JWTToken>
     */
    public ResponseEntity<AuthenticationResponse> generateJWTResponse(HttpServletResponse response, Authentication authentication, List<String> scopes) {
        String jwt = tokenProvider.createToken(authentication, false);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(((AuthUser) authentication.getPrincipal()).getId());
        AccessTokenUtils.createRefreshTokenCookie(refreshToken, response);

        // Generate IdToken if scope contains idtoken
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
