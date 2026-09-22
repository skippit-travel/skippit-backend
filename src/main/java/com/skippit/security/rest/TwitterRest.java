package com.skippit.security.rest;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.scribejava.core.model.*;
import com.github.scribejava.core.oauth.OAuth10aService;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.dto.auth.TwitterDto;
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
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;

/**
 * Twitter Rest
 *
 * @author TnT
 */
@RestController
@RequestMapping(value = "${skippit.rest.authentication-url}/twitter")
public class TwitterRest {

    private final UserService userService;
    private final AuthenticationService authenticationService;
    private final OAuth10aService twitterLinkService;
    private final OAuth10aService twitterLoginService;

    /**
     * Constructor
     *
     * @param userService UserService
     * @param authenticationService LoginService
     * @param twitterLinkService OAuth10aService
     * @param twitterLoginService OAuth10aService
     */
    @Autowired
    public TwitterRest(
            UserService userService,
            AuthenticationService authenticationService,
            @Qualifier(value = "TwitterLinkService")
            OAuth10aService twitterLinkService,
            @Qualifier(value = "TwitterLoginService")
            OAuth10aService twitterLoginService
    ) {
        this.userService = userService;
        this.authenticationService = authenticationService;
        this.twitterLinkService = twitterLinkService;
        this.twitterLoginService = twitterLoginService;
    }

    /**
     *
     * @param context "connect" or "link"
     * @return The response
     * @throws InterruptedException TwitterService possible exception
     * @throws ExecutionException TwitterService possible exception
     * @throws IOException TwitterService possible exception
     */
    @PostMapping(value = "/url")
    public ResponseEntity<Object> token(@RequestParam(value = "context", required = false) String context)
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

        // Send the response
        return ResponseEntity.ok(responseMap);
    }

    /**
     *
     * @param dto Twitter sign in details
     * @param response The http response where we set the refresh token cookie
     * @return The response
     * @throws InterruptedException TwitterService possible exception
     * @throws ExecutionException TwitterService possible exception
     * @throws IOException TwitterService possible exception
     */
    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(@RequestBody TwitterDto dto, HttpServletResponse response)
            throws InterruptedException, ExecutionException, IOException
    {
        if ( !matchesRequestToken(dto) ) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(AuthenticationError.of("social.twitter.token.mismatch"));
        }

        JsonNode twitterUser = callTwitter(twitterLoginService, dto);
        if ( twitterUser.get("id") == null ) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(AuthenticationError.of("social.twitter.user.not.found"));
        }

        String socialId = twitterUser.get("id").asText();
        String email = twitterUser.get("email") != null ? twitterUser.get("email").asText() : null;
        String[] name = twitterUser.get("name") != null ? twitterUser.get("name").asText().split(" ") : new String[] {};
        String firstName = name.length > 0 ? name[0] : "";
        String lastName = name.length > 1 ? name[1] : "";

        return authenticationService.socialLogin(socialId, email, firstName, lastName, dto.getRoles(), AuthProvider.TWITTER, response);
    }

    /**
     *
     * @param authUser Logged in user
     * @param dto Twitter sign in details
     * @return The response
     * @throws InterruptedException TwitterService possible exception
     * @throws ExecutionException TwitterService possible exception
     * @throws IOException TwitterService possible exception
     */
    @PostMapping("/link")
    public ResponseEntity<Object> link(@CurrentUser AuthUser authUser, @RequestBody TwitterDto dto)
            throws InterruptedException, ExecutionException, IOException
    {
        if ( authUser == null ) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body("");
        }

        if ( !matchesRequestToken(dto) ) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("social.twitter.token.mismatch");
        }

        JsonNode twitterUser = callTwitter(twitterLinkService, dto);
        if ( twitterUser.get("id") == null ) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("social.twitter.user.not.found");
        }

        String socialId = twitterUser.get("id").asText();
        String email = twitterUser.get("email") != null ? twitterUser.get("email").asText() : null;

        boolean hasConflict = userService
                .findBySocial(socialId, email)
                .map(User::getId)
                .filter(id -> !id.equals(authUser.getId()))
                .isPresent();

        if ( hasConflict ) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body("social.twitter.user.conflict");
        }

        userService.updateUserSocialDetails(authUser.getUsername(), email, socialId, AuthProvider.TWITTER);
        return ResponseEntity.ok("");
    }

    /**
     * The callback must return the request token this browser attempt started with
     *
     * @param dto Twitter sign in details
     * @return true if the returned oauth_token is the stored request token
     */
    private boolean matchesRequestToken(TwitterDto dto) {
        return dto.getToken() != null && dto.getToken().equals(dto.getOauthToken());
    }

    /**
     *
     * @param twitterService OAuth10aService
     * @param dto Twitter sign in details
     * @return The response
     * @throws IOException TwitterService possible exception
     * @throws ExecutionException TwitterService possible exception
     * @throws InterruptedException TwitterService possible exception
     */
    private JsonNode callTwitter(OAuth10aService twitterService, TwitterDto dto)
            throws IOException, ExecutionException, InterruptedException
    {
        String token = dto.getToken();
        String tokenSecret = dto.getTokenSecret();
        String oauthVerifier = dto.getOauthVerifier();

        // Get the access token
        OAuth1RequestToken requestToken = new OAuth1RequestToken(token, tokenSecret);
        OAuth1AccessToken accessToken = twitterService.getAccessToken(requestToken, oauthVerifier);

        // Get twitter user info
        OAuthRequest request = new OAuthRequest(Verb.GET, "https://api.twitter.com/1.1/account/verify_credentials.json");
        request.addParameter("include_email", "true");
        twitterService.signRequest(accessToken, request);
        Response twitterUser = twitterService.execute(request);

        // Convert twitter response to Json format
        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(twitterUser.getBody(), JsonNode.class);
    }
}