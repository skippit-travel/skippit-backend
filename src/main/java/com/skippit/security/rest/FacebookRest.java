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
import com.skippit.dto.auth.FacebookDto;
import com.skippit.model.user.AuthProvider;
import com.skippit.security.model.AuthenticationResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

@RestController
@RequestMapping("/authentication/facebook")
public class FacebookRest {
    private final SocialAuthService socialAuthService;
    private final OAuth20Service facebookService;
    private final ObjectMapper objectMapper;

    public FacebookRest(
            SocialAuthService socialAuthService,
            @Qualifier("FacebookService")
            OAuth20Service facebookService,
            ObjectMapper objectMapper
    ) {
        this.socialAuthService = socialAuthService;
        this.facebookService = facebookService;
        this.objectMapper = objectMapper;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(@RequestBody FacebookDto dto, HttpServletResponse response)
            throws InterruptedException, ExecutionException, IOException
    {
        Optional<Profile> profile = callFacebook("id,email,first_name,last_name", dto.getFbAccessToken());
        return socialAuthService.login(AuthProvider.FACEBOOK, profile, dto.getRoles(), response);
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
        OAuthRequest request = new OAuthRequest(Verb.GET, "https://graph.facebook.com/me");
        request.addQuerystringParameter("fields", fields);
        facebookService.signRequest(accessToken, request);
        Response response = facebookService.execute(request);

        JsonNode fbUser = objectMapper.readTree(response.getBody());
        if ( fbUser.get("id") == null ) {
            return Optional.empty();
        }

        String socialId = fbUser.get("id").asText();
        String email = fbUser.get("email") != null ? fbUser.get("email").asText() : null;
        String firstName = fbUser.get("first_name") != null ? fbUser.get("first_name").asText() : null;
        String lastName = fbUser.get("last_name") != null ? fbUser.get("last_name").asText() : null;

        // Facebook omits the email unless the user has confirmed it
        return Optional.of(new Profile(socialId, email, email != null, firstName, lastName));
    }
}
