package com.tnt.skipper.service.auth;

import com.tnt.skipper.model.role.Role;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.role.UserRoleAssocService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.common.OAuth2AccessToken;
import org.springframework.security.oauth2.provider.OAuth2Authentication;
import org.springframework.security.oauth2.provider.OAuth2Request;
import org.springframework.security.oauth2.provider.token.DefaultTokenServices;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
@Service(LoginService.SPRING_KEY)
public class LoginService {
    public static final String SPRING_KEY = "com.tnt.skipper.service.auth.LoginService";

    @Value("${skipper.auth.web.client-id}")
    private String clientId;

    private DefaultTokenServices tokenServices;
    private UserRoleAssocService userRoleAssocService;

    /**
     * Constructor
     *
     * @param tokenServices
     * @param userRoleAssocService
     */
    @Autowired
    public LoginService(DefaultTokenServices tokenServices, UserRoleAssocService userRoleAssocService) {
        this.tokenServices = tokenServices;
        this.userRoleAssocService = userRoleAssocService;
    }

    /**
     *
     * @param user
     * @return
     */
    public OAuth2AccessToken nativeWebLogin(User user) {

        // Get roles for user and convert to authorities
        List<Role> roles = userRoleAssocService.getRolesByUserId(user.getId());
        Set<GrantedAuthority> grantedAuthorities = roles
                .stream()
                .map(role -> new SimpleGrantedAuthority(role.getCode()))
                .collect(Collectors.toSet());

        // Setup authentication parameters
        Map<String, String> authParams = new HashMap<>();
        authParams.put("grant", "password");
        authParams.put("scope", "any token idtoken");
        authParams.put("client_id", clientId);
        authParams.put("username", user.getUsername());

        // Setup response types
        Set<String> responseTypes = new HashSet<>();
        responseTypes.add("password");

        // Setup scopes
        Set<String> scopes = new HashSet<>();
        scopes.add("any");
        scopes.add("token");
        scopes.add("idtoken");

        // Setup oauth2 request
        OAuth2Request request = new OAuth2Request(authParams, clientId, null, true, scopes, null, null, responseTypes, null);
        OAuth2Authentication authenticationRequest = new OAuth2Authentication(request, new UsernamePasswordAuthenticationToken(user, "N/A", grantedAuthorities));
        authenticationRequest.setAuthenticated(true);

        // Create jwt token
        OAuth2AccessToken jwtToken = tokenServices.createAccessToken(authenticationRequest);
        return jwtToken;
    }
}
