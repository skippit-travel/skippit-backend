package com.skippit.security.rest;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.scribejava.core.model.OAuth2AccessToken;
import com.github.scribejava.core.model.OAuthRequest;
import com.github.scribejava.core.model.Response;
import com.github.scribejava.core.model.Verb;
import com.github.scribejava.core.oauth.OAuth20Service;
import com.skippit.security.model.AuthUser;
import com.skippit.security.service.SocialAuthService;
import com.skippit.security.service.SocialAuthService.Profile;
import com.skippit.security.utils.CurrentUser;
import com.skippit.dto.auth.GoogleDto;
import com.skippit.model.user.AuthProvider;
import com.skippit.model.user.User;
import com.skippit.security.model.AuthenticationResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.regex.Pattern;

@RestController
@RequestMapping(value = "/authentication/google")
public class GoogleRest {
    private static final Pattern STATE_PATTERN = Pattern.compile("[A-Za-z0-9_-]{43}");

    private final SocialAuthService socialAuthService;
    private final OAuth20Service googleLinkService;
    private final OAuth20Service googleLoginService;
    private final ObjectMapper objectMapper;

    public GoogleRest(
            SocialAuthService socialAuthService,
            @Qualifier("GoogleLinkService") OAuth20Service googleLinkService,
            @Qualifier("GoogleLoginService") OAuth20Service googleLoginService,
            ObjectMapper objectMapper
    ) {
        this.socialAuthService = socialAuthService;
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
        Optional<Profile> profile = callGoogle(googleLoginService, dto.getAuthenticationCode());
        return socialAuthService.login(AuthProvider.GOOGLE, profile, dto.getRoles(), response);
    }

    @PostMapping("/link")
    public User google(@CurrentUser AuthUser authUser, @RequestBody GoogleDto googleDto)
            throws InterruptedException, ExecutionException, IOException
    {
        if ( authUser == null ) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        return socialAuthService.link(authUser, AuthProvider.GOOGLE, callGoogle(googleLinkService, googleDto.getAuthenticationCode()));
    }

    private Optional<Profile> callGoogle(OAuth20Service googleService, String authenticationCode)
            throws IOException, ExecutionException, InterruptedException
    {
        OAuth2AccessToken accessToken = googleService.getAccessToken(authenticationCode);

        OAuthRequest request = new OAuthRequest(Verb.GET, "https://www.googleapis.com/oauth2/v2/userinfo?alt=json");
        googleService.signRequest(accessToken, request);
        Response response = googleService.execute(request);
        if ( response.getCode() != 200 ) {
            return Optional.empty();
        }

        JsonNode googleJson = objectMapper.readTree(response.getBody());
        String socialId = googleJson.get("id").asText();
        String email = googleJson.path("email").asText(null);
        boolean emailVerified = googleJson.path("verified_email").asBoolean(false);
        String firstName = googleJson.path("given_name").asText(null);
        String lastName = googleJson.path("family_name").asText(null);

        return Optional.of(new Profile(socialId, email, emailVerified, firstName, lastName));
    }
}
