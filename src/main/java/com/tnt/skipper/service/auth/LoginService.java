package com.tnt.skipper.service.auth;

import com.tnt.skipper.config.oauth.authserver.AccessTokenUtils;
import com.tnt.skipper.config.oauth.authserver.AuthUser;
import com.tnt.skipper.model.user.AuthProvider;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.register.RegisterService;
import com.tnt.skipper.service.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.oauth2.common.OAuth2AccessToken;
import org.springframework.security.oauth2.provider.OAuth2Authentication;
import org.springframework.security.oauth2.provider.OAuth2Request;
import org.springframework.security.oauth2.provider.token.DefaultTokenServices;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletResponse;
import java.time.ZonedDateTime;
import java.util.*;

/**
 *
 * @author TnT
 *
 */
@Service(LoginService.SPRING_KEY)
@Transactional(propagation= Propagation.REQUIRED)
public class LoginService {
    public static final String SPRING_KEY = "com.tnt.skipper.service.auth.LoginService";

    @Value("${skippit.oauth2.client.web-react.client-id}")
    private String clientId;

    @Value("${skippit.oauth2.client.web-react.client-secret}")
    private String clientSecret;

    private final UserService userService;
    private final RegisterService registerService;
    private final DefaultTokenServices tokenServices;

    /**
     * Constructor
     *
     * @param userService UserService
     * @param registerService RegisterService
     * @param tokenServices DefaultTokenServices
     */
    @Autowired
    public LoginService(UserService userService, RegisterService registerService, DefaultTokenServices tokenServices) {
        this.userService = userService;
        this.registerService = registerService;
        this.tokenServices = tokenServices;
    }

    /**
     *
     * @param user Logged in user
     * @return The response
     */
    public OAuth2AccessToken nativeWebLogin(User user, HttpServletResponse response) {

        // Create the oauth2 request
        OAuth2Authentication authentication = convertAuthentication(user);

        // Create the JWT token
        OAuth2AccessToken jwtToken = tokenServices.createAccessToken(authentication);

        // Create the new access token based on Spring's one
        return AccessTokenUtils.processAccessToken(jwtToken, response);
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
    public ResponseEntity<Object> socialLogin(
            String socialId,
            String email,
            String firstName,
            String lastName,
            List<String> roles,
            AuthProvider provider,
            HttpServletResponse response
    ) {
        // Try to find user on database
        Optional<User> user = userService.findBySocial(socialId, email);

        // If user exists add social data and save
        if (user.isPresent()) {
            User u = user.get();
            u.setLastLogin(ZonedDateTime.now());
            u.getCredentials().setSocialId(socialId, AuthProvider.FACEBOOK);
            u.getCredentials().setSocialEmail(email, AuthProvider.FACEBOOK);
            u = userService.save(u);
            OAuth2AccessToken jwtToken = nativeWebLogin(u, response);
            return ResponseEntity.ok(jwtToken);
        }
        // if it's the first time the user is signing in from Social Media, create native user object
        else {
            User u = registerService.createSocialUser(socialId, email, firstName, lastName, roles, provider);
            OAuth2AccessToken jwtToken = nativeWebLogin(u, response);
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(jwtToken);
        }
    }

    /**
     *
     * @param user User entity
     * @return The created OAuth2Authentication
     */
    private OAuth2Authentication convertAuthentication(User user) {

        // Setup authentication parameters
        Map<String, String> authorizationParameters = new HashMap<>();
        authorizationParameters.put("grant_type", "password");
        authorizationParameters.put("scope", "token idtoken");
        authorizationParameters.put("client_id", clientId);
        authorizationParameters.put("client_secret", clientSecret);
        authorizationParameters.put("username", user.getCredentials().getEmail());

        // Setup response types
        Set<String> responseTypes = new HashSet<>();
        responseTypes.add("password");

        // Setup scopes
        Set<String> scopes = new HashSet<>();
        scopes.add("token");
        scopes.add("idtoken");

        AuthUser authUser = new AuthUser(
                user.getId(),
                user.getName(),
                user.getCredentials().getEmail(),
                user.getCredentials().getPassword(),
                user.getAuthorities()
        );

        // Setup oauth2 request
        OAuth2Request request = new OAuth2Request(
                authorizationParameters,
                clientId,
                null,
                true,
                scopes,
                null,
                null,
                responseTypes,
                null
        );

        OAuth2Authentication authenticationRequest = new OAuth2Authentication(
                request,
                new UsernamePasswordAuthenticationToken(authUser,
                        "N/A",
                        user.getAuthorities())
        );
        authenticationRequest.setAuthenticated(true);

        return authenticationRequest;
    }
}
