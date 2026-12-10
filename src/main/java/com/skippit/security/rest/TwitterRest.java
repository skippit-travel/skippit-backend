package com.skippit.security.rest;

import com.skippit.config.SkippitProperties;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import com.github.scribejava.core.model.*;
import com.github.scribejava.core.oauth.OAuth10aService;
import com.skippit.security.model.AuthUser;
import com.skippit.security.model.AuthenticationResponse;
import com.skippit.security.model.TwitterDto;
import com.skippit.security.service.SocialAuthService;
import com.skippit.security.service.SocialAuthService.Profile;
import com.skippit.security.utils.CurrentUser;
import com.skippit.user.AuthProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

@RestController
@RequestMapping(value = "/authentication/twitter")
public class TwitterRest {
    private final SocialAuthService socialAuthService;
    private final OAuth10aService twitterLinkService;
    private final OAuth10aService twitterLoginService;
    private final JsonMapper jsonMapper;
    private final String apiUrl;

    public TwitterRest(
            SocialAuthService socialAuthService,
            @Qualifier(value = "TwitterLinkService")
            OAuth10aService twitterLinkService,
            @Qualifier(value = "TwitterLoginService")
            OAuth10aService twitterLoginService,
            JsonMapper jsonMapper,
            SkippitProperties skippitProperties
    ) {
        this.socialAuthService = socialAuthService;
        this.twitterLinkService = twitterLinkService;
        this.twitterLoginService = twitterLoginService;
        this.jsonMapper = jsonMapper;
        this.apiUrl = skippitProperties.getSecurity().getProvider().getTwitter().getApiUrl();
    }

    @PostMapping(value = "/url")
    public Map<String, String> token(@RequestParam(value = "context", required = false) String context)
            throws InterruptedException, ExecutionException, IOException
    {
        OAuth1RequestToken requestToken =
                "link".equals(context)
                        ? twitterLinkService.getRequestToken()
                        : twitterLoginService.getRequestToken();
        String authUrl =
                "link".equals(context)
                        ? twitterLinkService.getAuthorizationUrl(requestToken)
                        : twitterLoginService.getAuthorizationUrl(requestToken);

        Map<String, String> responseMap = new HashMap<>();
        responseMap.put("token", requestToken.getToken());
        responseMap.put("tokenSecret", requestToken.getTokenSecret());
        responseMap.put("authUrl", authUrl);

        return responseMap;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(@RequestBody TwitterDto dto, HttpServletRequest request, HttpServletResponse response)
            throws InterruptedException, ExecutionException, IOException
    {
        Optional<Profile> profile = callTwitter(twitterLoginService, dto);
        return socialAuthService.login(AuthProvider.TWITTER, profile, dto.getRoles(), request, response);
    }

    @PostMapping("/link")
    public void link(@CurrentUser AuthUser authUser, @RequestBody TwitterDto dto)
            throws InterruptedException, ExecutionException, IOException
    {
        if ( authUser == null ) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        socialAuthService.link(authUser, AuthProvider.TWITTER, callTwitter(twitterLinkService, dto));
    }

    private Optional<Profile> callTwitter(OAuth10aService twitterService, TwitterDto dto)
            throws IOException, ExecutionException, InterruptedException
    {
        String token = dto.getToken();
        String tokenSecret = dto.getTokenSecret();
        String oauthVerifier = dto.getOauthVerifier();

        OAuth1RequestToken requestToken = new OAuth1RequestToken(token, tokenSecret);
        OAuth1AccessToken accessToken = twitterService.getAccessToken(requestToken, oauthVerifier);

        OAuthRequest request = new OAuthRequest(Verb.GET, apiUrl + "/1.1/account/verify_credentials.json");
        request.addParameter("include_email", "true");
        twitterService.signRequest(accessToken, request);
        Response response = twitterService.execute(request);

        JsonNode twitterUser = jsonMapper.readTree(response.getBody());
        if ( twitterUser.get("id") == null ) {
            return Optional.empty();
        }

        String socialId = twitterUser.get("id").asString();
        String email = twitterUser.get("email") != null ? twitterUser.get("email").asString() : null;
        String[] name = twitterUser.get("name") != null ? twitterUser.get("name").asString().split(" ") : new String[] {};
        String firstName = name.length > 0 ? name[0] : "";
        String lastName = name.length > 1 ? name[1] : "";

        // X returns the email only when the user has verified it
        return Optional.of(new Profile(socialId, email, email != null, firstName, lastName));
    }
}
