package com.skippit.security.rest;

import com.skippit.config.SkippitProperties;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import com.github.scribejava.core.model.OAuth2AccessToken;
import com.github.scribejava.core.model.OAuthRequest;
import com.github.scribejava.core.model.Response;
import com.github.scribejava.core.model.Verb;
import com.github.scribejava.core.oauth.OAuth20Service;
import com.skippit.security.model.AuthUser;
import com.skippit.security.model.AuthenticationResponse;
import com.skippit.security.model.GoogleDto;
import com.skippit.security.model.IdTokenDto;
import com.skippit.security.service.IdTokenVerifier;
import com.skippit.security.service.SocialAuthService;
import com.skippit.security.service.SocialAuthService.Profile;
import com.skippit.security.utils.CurrentUser;
import com.skippit.user.AuthProvider;
import com.skippit.user.User;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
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
    private final JsonMapper jsonMapper;
    private final String userinfoUrl;
    private final IdTokenVerifier idTokenVerifier;

    public GoogleRest(
            SocialAuthService socialAuthService,
            @Qualifier("GoogleLinkService") OAuth20Service googleLinkService,
            @Qualifier("GoogleLoginService") OAuth20Service googleLoginService,
            JsonMapper jsonMapper,
            SkippitProperties skippitProperties
    ) {
        this.socialAuthService = socialAuthService;
        this.googleLinkService = googleLinkService;
        this.googleLoginService = googleLoginService;
        this.jsonMapper = jsonMapper;
        var google = skippitProperties.getSecurity().getProvider().getGoogle();
        this.userinfoUrl = google.getUserinfoUrl();
        this.idTokenVerifier = new IdTokenVerifier(google.getJwksUri(), google.getIssuers(), google.getAudiences());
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
    public ResponseEntity<AuthenticationResponse> google(@RequestBody GoogleDto dto, HttpServletRequest request, HttpServletResponse response)
            throws InterruptedException, ExecutionException, IOException
    {
        Optional<Profile> profile = callGoogle(googleLoginService, dto.getAuthenticationCode());
        return socialAuthService.login(AuthProvider.GOOGLE, profile, dto.getRoles(), request, response);
    }

    @PostMapping("/id-token")
    public ResponseEntity<AuthenticationResponse> idToken(@Valid @RequestBody IdTokenDto dto, HttpServletRequest request, HttpServletResponse response) {
        Optional<Profile> profile = idTokenVerifier.verify(dto.getIdToken()).map(jwt -> new Profile(
                jwt.getSubject(),
                jwt.getClaimAsString("email"),
                IdTokenVerifier.isTrue(jwt.getClaim("email_verified")),
                jwt.getClaimAsString("given_name"),
                jwt.getClaimAsString("family_name")
        ));
        return socialAuthService.login(AuthProvider.GOOGLE, profile, dto.getRoles(), request, response);
    }

    @PostMapping("/link")
    public void link(@CurrentUser AuthUser authUser, @RequestBody GoogleDto googleDto)
            throws InterruptedException, ExecutionException, IOException
    {
        if ( authUser == null ) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        socialAuthService.link(authUser, AuthProvider.GOOGLE, callGoogle(googleLinkService, googleDto.getAuthenticationCode()));
    }

    private Optional<Profile> callGoogle(OAuth20Service googleService, String authenticationCode)
            throws IOException, ExecutionException, InterruptedException
    {
        OAuth2AccessToken accessToken = googleService.getAccessToken(authenticationCode);

        OAuthRequest request = new OAuthRequest(Verb.GET, userinfoUrl);
        googleService.signRequest(accessToken, request);
        Response response = googleService.execute(request);
        if ( response.getCode() != 200 ) {
            return Optional.empty();
        }

        JsonNode googleJson = jsonMapper.readTree(response.getBody());
        String socialId = googleJson.get("id").asString();
        String email = googleJson.path("email").asString(null);
        boolean emailVerified = googleJson.path("verified_email").asBoolean(false);
        String firstName = googleJson.path("given_name").asString(null);
        String lastName = googleJson.path("family_name").asString(null);

        return Optional.of(new Profile(socialId, email, emailVerified, firstName, lastName));
    }
}
