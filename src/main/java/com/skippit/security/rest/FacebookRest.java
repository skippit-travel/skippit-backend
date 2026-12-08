package com.skippit.security.rest;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.scribejava.core.model.OAuth2AccessToken;
import com.github.scribejava.core.model.OAuthRequest;
import com.github.scribejava.core.model.Response;
import com.github.scribejava.core.model.Verb;
import com.github.scribejava.core.oauth.OAuth20Service;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.dto.auth.FacebookDto;
import com.skippit.model.user.AuthProvider;
import com.skippit.model.user.User;
import com.skippit.security.model.AuthenticationError;
import com.skippit.security.model.AuthenticationResponse;
import com.skippit.security.service.AuthenticationService;
import com.skippit.service.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.concurrent.ExecutionException;

/**
 * Facebook Rest
 *
 * @author TnT
 */
@RestController
@RequestMapping("/authentication/facebook")
public class FacebookRest {

    private final UserService userService;
    private final AuthenticationService authenticationService;
    private final OAuth20Service facebookService;
    private final ObjectMapper objectMapper;

    /**
     * Constructor
     *
     * @param userService UserService
     * @param authenticationService LoginService
     * @param facebookService OAuth20Service
     */
    @Autowired
    public FacebookRest(
            UserService userService,
            AuthenticationService authenticationService,
            @Qualifier("FacebookService")
            OAuth20Service facebookService,
            ObjectMapper objectMapper
    ) {
        this.userService = userService;
        this.authenticationService = authenticationService;
        this.facebookService = facebookService;
        this.objectMapper = objectMapper;
    }

    /**
     *
     * @param dto Facebook sing in details
     * @param response The http response where we set the refresh token cookie
     * @return The response
     * @throws InterruptedException FacebookService possible exception
     * @throws ExecutionException FacebookService possible exception
     * @throws IOException FacebookService possible exception
     */
    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(@RequestBody FacebookDto dto, HttpServletResponse response)
            throws InterruptedException, ExecutionException, IOException
    {
        JsonNode fbUser = callFacebook("id,email,first_name,last_name", dto.getFbAccessToken());
        if ( fbUser.get("id") == null ) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(AuthenticationError.of("social.facebook.user.not.found"));
        }

        String socialId = fbUser.get("id").asText();
        String email = fbUser.get("email") != null ? fbUser.get("email").asText() : null;
        String firstName = fbUser.get("first_name") != null ? fbUser.get("first_name").asText() : null;
        String lastName = fbUser.get("last_name") != null ? fbUser.get("last_name").asText() : null;

        // Facebook omits the email unless the user has confirmed it
        return authenticationService.socialLogin(socialId, email, email != null, firstName, lastName, dto.getRoles(), AuthProvider.FACEBOOK, response);
    }

    /**
     *
     * @param authUser Logged in user
     * @param fbDto Facebook sing in details
     * @return The response
     * @throws InterruptedException FacebookService possible exception
     * @throws ExecutionException FacebookService possible exception
     * @throws IOException FacebookService possible exception
     */
    @PostMapping("/link")
    public ResponseEntity<Object> link(@CurrentUser AuthUser authUser, @RequestBody FacebookDto fbDto)
            throws InterruptedException, ExecutionException, IOException
    {
        if ( authUser == null ) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body("");
        }

        JsonNode fbUser = callFacebook("id,email", fbDto.getFbAccessToken());
        if ( fbUser.get("id") == null ) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("social.facebook.user.not.found");
        }

        String socialId = fbUser.get("id").asText();
        String email = fbUser.get("email") != null ? fbUser.get("email").asText() : null;

        boolean hasConflict = userService
                .findBySocial(AuthProvider.FACEBOOK, socialId, email)
                .map(User::getId)
                .filter(id -> !id.equals(authUser.getId()))
                .isPresent();

        if ( hasConflict ) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body("social.facebook.user.conflict");
        }

        userService.updateUserSocialDetails(authUser.getUsername(), email, socialId, AuthProvider.FACEBOOK);
        return ResponseEntity.ok("");
    }

    /**
     *
     * @param fields Field to fetch from facebook
     * @param facebookToken The facebook access token
     * @return The facebook user
     * @throws IOException FacebookService possible exception
     * @throws ExecutionException FacebookService possible exception
     * @throws InterruptedException FacebookService possible exception
     */
    private JsonNode callFacebook(String fields, String facebookToken)
            throws IOException, ExecutionException, InterruptedException
    {
        // Call facebook
        OAuth2AccessToken accessToken = new OAuth2AccessToken(facebookToken);
        OAuthRequest request = new OAuthRequest(Verb.GET, "https://graph.facebook.com/me");
        request.addQuerystringParameter("fields", fields);
        facebookService.signRequest(accessToken, request);
        Response fbUser = facebookService.execute(request);

        return objectMapper.readTree(fbUser.getBody());
    }
}