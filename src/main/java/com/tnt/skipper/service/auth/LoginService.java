package com.tnt.skipper.service.auth;

import com.tnt.skipper.config.oauth.authserver.AccessTokenUtils;
import com.tnt.skipper.config.oauth.authserver.AuthUser;
import com.tnt.skipper.model.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.oauth2.common.OAuth2AccessToken;
import org.springframework.security.oauth2.provider.OAuth2Authentication;
import org.springframework.security.oauth2.provider.OAuth2Request;
import org.springframework.security.oauth2.provider.token.DefaultTokenServices;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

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

    private final DefaultTokenServices tokenServices;

    /**
     * Constructor
     *
     * @param tokenServices DefaultTokenServices
     */
    @Autowired
    public LoginService(DefaultTokenServices tokenServices) {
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
     *
     * @param user ExperlyUser
     * @return The created OAuth2Authentication
     */
    private OAuth2Authentication convertAuthentication(User user) {

        // Setup authentication parameters
        Map<String, String> authorizationParameters = new HashMap<>();
        authorizationParameters.put("grant_type", "password");
        authorizationParameters.put("scope", "token idtoken");
        authorizationParameters.put("client_id", clientId);
        authorizationParameters.put("client_secret", clientSecret);
        authorizationParameters.put("username", user.getEmail());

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
                user.getEmail(),
                user.getPassword(),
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
