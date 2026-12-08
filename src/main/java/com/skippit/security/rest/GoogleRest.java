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
import com.skippit.dto.auth.GoogleDto;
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
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.concurrent.ExecutionException;
import java.util.regex.Pattern;

/**
 * Google Authentication rest endpoints
 *
 * @author TnT
 */
@RestController
@RequestMapping(value = "${skippit.rest.authentication-url}/google")
public class GoogleRest {

    private static final Pattern STATE_PATTERN = Pattern.compile("[A-Za-z0-9_-]{43}");

    private final UserService userService;
    private final AuthenticationService authenticationService;
    private final OAuth20Service googleLinkService;
    private final OAuth20Service googleLoginService;

    /**
     * Constructor
     *
     * @param userService UserService
     * @param authenticationService LoginService
     * @param googleLinkService OAuth20Service
     * @param googleLoginService OAuth20Service
     */
    @Autowired
    public GoogleRest(
            UserService userService,
            AuthenticationService authenticationService,
            @Qualifier("GoogleLinkService") OAuth20Service googleLinkService,
            @Qualifier("GoogleLoginService") OAuth20Service googleLoginService
    ) {
        this.userService = userService;
        this.authenticationService = authenticationService;
        this.googleLinkService = googleLinkService;
        this.googleLoginService = googleLoginService;
    }

    /**
     * Get the Google authentication server url
     *
     * @param context "login" or "link"
     * @param state Browser-generated value that Google returns to the callback page (32 random bytes, base64url)
     * @return The authentication url
     */
    @PostMapping("/url")
    public ResponseEntity<Object> url(@RequestParam(value = "context") String context, @RequestParam(value = "state", required = false) String state) {

        if ( state == null || !STATE_PATTERN.matcher(state).matches() ) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("oauth.google.error.state.invalid");
        }
        if ( "login".equals(context) ) {
            return ResponseEntity.ok(googleLoginService.getAuthorizationUrl(state));
        }
        else if ( "link".equals(context) ) {
            return ResponseEntity.ok(googleLinkService.getAuthorizationUrl(state));
        }
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body("oauth.google.error.context.null");
    }

    /**
     *
     * @param dto Google sing in details
     * @param response The http response where we set the refresh token cookie
     * @return The response
     * @throws InterruptedException Google service possible exception
     * @throws ExecutionException Google service possible exception
     * @throws IOException Google service possible exception
     */
    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> google(@RequestBody GoogleDto dto, HttpServletResponse response)
            throws InterruptedException, ExecutionException, IOException
    {
        Response googleResponse = callGoogle(googleLoginService, dto.getAuthenticationCode());
        if ( googleResponse.getCode() != 200 ) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(AuthenticationError.of("social.google.user.not.found"));
        }

        ObjectMapper mapper = new ObjectMapper();
        JsonNode googleJson = mapper.readValue(googleResponse.getBody(), JsonNode.class);
        String socialId = googleJson.get("id").asText();
        String email = googleJson.path("email").asText(null);
        boolean emailVerified = googleJson.path("verified_email").asBoolean(false);
        String firstName = googleJson.path("given_name").asText(null);
        String lastName = googleJson.path("family_name").asText(null);

        return authenticationService.socialLogin(socialId, email, emailVerified, firstName, lastName, dto.getRoles(), AuthProvider.GOOGLE, response);
    }

    /**
     *
     * @param authUser Logged in user
     * @param googleDto Google sing in details
     * @return The response
     * @throws InterruptedException Google service possible exception
     * @throws ExecutionException Google service possible exception
     * @throws IOException Google service possible exception
     */
    @PostMapping("/link")
    public ResponseEntity<Object> google(@CurrentUser AuthUser authUser, @RequestBody GoogleDto googleDto)
            throws InterruptedException, ExecutionException, IOException
    {
        if ( authUser == null ) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body("");
        }

        Response googleResponse = callGoogle(googleLinkService, googleDto.getAuthenticationCode());
        if ( googleResponse.getCode() != 200 ) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("social.google.user.not.found");
        }

        ObjectMapper mapper = new ObjectMapper();
        JsonNode googleJson = mapper.readValue(googleResponse.getBody(), JsonNode.class);
        String socialId = googleJson.get("id").asText();
        String email = googleJson.path("email").asText(null);
        String verifiedEmail = googleJson.path("verified_email").asBoolean(false) ? email : null;

        boolean hasConflict = userService
                .findBySocial(AuthProvider.GOOGLE, socialId, verifiedEmail)
                .map(User::getId)
                .filter(id -> !id.equals(authUser.getId()))
                .isPresent();

        if ( hasConflict ) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body("social.google.user.conflict");
        }

        User user = userService.updateUserSocialDetails(authUser.getUsername(), email, socialId, AuthProvider.GOOGLE);
        return ResponseEntity.ok(user);
    }

    /**
     *
     * @param googleService OAuth20Service
     * @param authenticationCode The google authentication code
     * @return The google response
     * @throws IOException Google service possible exception
     * @throws ExecutionException Google service possible exception
     * @throws InterruptedException Google service possible exception
     */
    private Response callGoogle(OAuth20Service googleService, String authenticationCode)
            throws IOException, ExecutionException, InterruptedException
    {
        OAuth2AccessToken accessToken = googleService.getAccessToken(authenticationCode);

        OAuthRequest request = new OAuthRequest(Verb.GET, "https://www.googleapis.com/oauth2/v2/userinfo?alt=json");
        googleService.signRequest(accessToken, request);
        return googleService.execute(request);
    }
}
