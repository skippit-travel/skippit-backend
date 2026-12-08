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
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.concurrent.ExecutionException;
import java.util.regex.Pattern;

@RestController
@RequestMapping(value = "/authentication/google")
public class GoogleRest {
    private static final Pattern STATE_PATTERN = Pattern.compile("[A-Za-z0-9_-]{43}");

    private final UserService userService;
    private final AuthenticationService authenticationService;
    private final OAuth20Service googleLinkService;
    private final OAuth20Service googleLoginService;
    private final ObjectMapper objectMapper;

    public GoogleRest(
            UserService userService,
            AuthenticationService authenticationService,
            @Qualifier("GoogleLinkService") OAuth20Service googleLinkService,
            @Qualifier("GoogleLoginService") OAuth20Service googleLoginService,
            ObjectMapper objectMapper
    ) {
        this.userService = userService;
        this.authenticationService = authenticationService;
        this.googleLinkService = googleLinkService;
        this.googleLoginService = googleLoginService;
        this.objectMapper = objectMapper;
    }

    @PostMapping("/url")
    public String url(@RequestParam(value = "context") String context, @RequestParam(value = "state", required = false) String state) {
        if ( state == null || !STATE_PATTERN.matcher(state).matches() ) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        if ( "login".equals(context) ) {
            return googleLoginService.getAuthorizationUrl(state);
        }
        else if ( "link".equals(context) ) {
            return googleLinkService.getAuthorizationUrl(state);
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
    }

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

        JsonNode googleJson = objectMapper.readTree(googleResponse.getBody());
        String socialId = googleJson.get("id").asText();
        String email = googleJson.path("email").asText(null);
        boolean emailVerified = googleJson.path("verified_email").asBoolean(false);
        String firstName = googleJson.path("given_name").asText(null);
        String lastName = googleJson.path("family_name").asText(null);

        return authenticationService.socialLogin(socialId, email, emailVerified, firstName, lastName, dto.getRoles(), AuthProvider.GOOGLE, response);
    }

    @PostMapping("/link")
    public User google(@CurrentUser AuthUser authUser, @RequestBody GoogleDto googleDto)
            throws InterruptedException, ExecutionException, IOException
    {
        if ( authUser == null ) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        Response googleResponse = callGoogle(googleLinkService, googleDto.getAuthenticationCode());
        if ( googleResponse.getCode() != 200 ) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        JsonNode googleJson = objectMapper.readTree(googleResponse.getBody());
        String socialId = googleJson.get("id").asText();
        String email = googleJson.path("email").asText(null);
        String verifiedEmail = googleJson.path("verified_email").asBoolean(false) ? email : null;

        boolean hasConflict = userService
                .findBySocial(AuthProvider.GOOGLE, socialId, verifiedEmail)
                .map(User::getId)
                .filter(id -> !id.equals(authUser.getId()))
                .isPresent();

        if ( hasConflict ) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }

        return userService.updateUserSocialDetails(authUser.getUsername(), email, socialId, AuthProvider.GOOGLE);
    }

    private Response callGoogle(OAuth20Service googleService, String authenticationCode)
            throws IOException, ExecutionException, InterruptedException
    {
        OAuth2AccessToken accessToken = googleService.getAccessToken(authenticationCode);

        OAuthRequest request = new OAuthRequest(Verb.GET, "https://www.googleapis.com/oauth2/v2/userinfo?alt=json");
        googleService.signRequest(accessToken, request);
        return googleService.execute(request);
    }
}
