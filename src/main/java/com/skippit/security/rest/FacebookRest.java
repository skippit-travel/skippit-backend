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
import com.skippit.security.model.FacebookDto;
import com.skippit.security.model.IdTokenDto;
import com.skippit.security.service.IdTokenVerifier;
import com.skippit.security.service.SocialAuthService;
import com.skippit.security.service.SocialAuthService.Profile;
import com.skippit.security.utils.CurrentUser;
import com.skippit.user.AuthProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

@RestController
@RequestMapping("/authentication/facebook")
public class FacebookRest {
    private final SocialAuthService socialAuthService;
    private final OAuth20Service facebookService;
    private final JsonMapper jsonMapper;
    private final String graphUrl;
    private final IdTokenVerifier limitedLoginVerifier;

    public FacebookRest(
            SocialAuthService socialAuthService,
            @Qualifier("FacebookService")
            OAuth20Service facebookService,
            JsonMapper jsonMapper,
            SkippitProperties skippitProperties
    ) {
        this.socialAuthService = socialAuthService;
        this.facebookService = facebookService;
        this.jsonMapper = jsonMapper;
        var facebook = skippitProperties.getSecurity().getProvider().getFacebook();
        this.graphUrl = facebook.getGraphUrl();
        this.limitedLoginVerifier = new IdTokenVerifier(facebook.getJwksUri(), List.of(facebook.getIssuer()), List.of(facebook.getAppId()));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(@RequestBody FacebookDto dto, HttpServletRequest request, HttpServletResponse response)
            throws InterruptedException, ExecutionException, IOException
    {
        Optional<Profile> profile = callFacebook("id,email,first_name,last_name", dto.getFbAccessToken());
        return socialAuthService.login(AuthProvider.FACEBOOK, profile, dto.getRoles(), request, response);
    }

    @PostMapping("/id-token")
    public ResponseEntity<AuthenticationResponse> idToken(@Valid @RequestBody IdTokenDto dto, HttpServletRequest request, HttpServletResponse response) {
        Optional<Profile> profile = limitedLoginVerifier.verify(dto.getIdToken()).map(jwt -> {
            String email = jwt.getClaimAsString("email");
            return new Profile(jwt.getSubject(), email, email != null, jwt.getClaimAsString("given_name"), jwt.getClaimAsString("family_name"));
        });
        return socialAuthService.login(AuthProvider.FACEBOOK, profile, dto.getRoles(), request, response);
    }

    @PostMapping("/link")
    public void link(@CurrentUser AuthUser authUser, @RequestBody FacebookDto fbDto)
            throws InterruptedException, ExecutionException, IOException
    {
        if ( authUser == null ) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        socialAuthService.link(authUser, AuthProvider.FACEBOOK, callFacebook("id,email", fbDto.getFbAccessToken()));
    }

    private Optional<Profile> callFacebook(String fields, String facebookToken)
            throws IOException, ExecutionException, InterruptedException
    {
        OAuth2AccessToken accessToken = new OAuth2AccessToken(facebookToken);
        OAuthRequest request = new OAuthRequest(Verb.GET, graphUrl + "/me");
        request.addQuerystringParameter("fields", fields);
        facebookService.signRequest(accessToken, request);
        Response response = facebookService.execute(request);

        JsonNode fbUser = jsonMapper.readTree(response.getBody());
        if ( fbUser.get("id") == null ) {
            return Optional.empty();
        }

        String socialId = fbUser.get("id").asString();
        String email = fbUser.get("email") != null ? fbUser.get("email").asString() : null;
        String firstName = fbUser.get("first_name") != null ? fbUser.get("first_name").asString() : null;
        String lastName = fbUser.get("last_name") != null ? fbUser.get("last_name").asString() : null;

        // Facebook omits the email unless the user has confirmed it
        return Optional.of(new Profile(socialId, email, email != null, firstName, lastName));
    }
}
