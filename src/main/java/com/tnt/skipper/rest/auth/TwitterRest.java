package com.tnt.skipper.rest.auth;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.scribejava.core.model.*;
import com.github.scribejava.core.oauth.OAuth10aService;
import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
import com.tnt.skipper.config.oauth.resourceserver.CurrentUser;
import com.tnt.skipper.dto.auth.TwitterDto;
import com.tnt.skipper.model.user.SocialProvider;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.auth.LoginService;
import com.tnt.skipper.service.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.common.OAuth2AccessToken;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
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
@RequestMapping(value = "${skippit.rest.oauth-url}/twitter")
public class TwitterRest {

    private final UserService userService;
    private final LoginService loginService;
    private final OAuth10aService twitterLinkService;
    private final OAuth10aService twitterConnectService;

    /**
     * Constructor
     *
     * @param userService UserService
     * @param loginService LoginService
     * @param twitterLinkService OAuth10aService
     * @param twitterConnectService OAuth10aService
     */
    @Autowired
    public TwitterRest(
            UserService userService,
            LoginService loginService,
            @Qualifier(value = "TwitterLinkService")
            OAuth10aService twitterLinkService,
            @Qualifier(value = "TwitterConnectService")
            OAuth10aService twitterConnectService
    ) {
        this.userService = userService;
        this.loginService = loginService;
        this.twitterLinkService = twitterLinkService;
        this.twitterConnectService = twitterConnectService;
    }

    /**
     *
     * @param context "connect" or "link"
     * @return The response
     * @throws InterruptedException TwitterService possible exception
     * @throws ExecutionException TwitterService possible exception
     * @throws IOException TwitterService possible exception
     */
    @PostMapping(value = "/token")
    public ResponseEntity<Object> token(@RequestParam(value = "context", required = false) String context)
            throws InterruptedException, ExecutionException, IOException
    {

        OAuth1RequestToken requestToken =
                "link".equals(context)
                        ? twitterLinkService.getRequestToken()
                        : twitterConnectService.getRequestToken();
        String authUrl =
                "link".equals(context)
                        ? twitterLinkService.getAuthorizationUrl(requestToken)
                        : twitterConnectService.getAuthorizationUrl(requestToken);

        Map<String, String> responseMap = new HashMap<>();
        responseMap.put("token", requestToken.getToken());
        responseMap.put("tokenSecret", requestToken.getTokenSecret());
        responseMap.put("authUrl", authUrl);

        // Send the response
        return ResponseEntity.ok(responseMap);
    }

    /**
     *
     * @param authUser Logged in user
     * @param context "connect" or "link"
     * @param dto Twitter sign in details
     * @param response The http response where we set the refresh token cookie
     * @return The response
     * @throws InterruptedException TwitterService possible exception
     * @throws ExecutionException TwitterService possible exception
     * @throws IOException TwitterService possible exception
     */
    @PostMapping("/{context}")
    public ResponseEntity<Object> twitter(
            @CurrentUser AuthUser authUser,
            @PathVariable String context,
            @RequestBody TwitterDto dto,
            HttpServletResponse response
    )
            throws InterruptedException, ExecutionException, IOException
    {
        OAuth10aService twitterService = null;
        if ( "login".equals(context) ) {
            twitterService = twitterConnectService;
        }
        else if ( "link".equals(context) ) {
            twitterService = twitterLinkService;
        }
        if ( twitterService == null ) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("");
        }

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
        JsonNode twitterUserJson = mapper.readValue(twitterUser.getBody(), JsonNode.class);

        if ( twitterUserJson.get("id") == null ) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("social.twitter.user.not.found");
        }

        String socialId = twitterUserJson.get("id").asText();
        String email = twitterUserJson.get("email") != null ? twitterUserJson.get("email").asText() : null;
        String[] name = twitterUserJson.get("name") != null ? twitterUserJson.get("name").asText().split(" ") : new String[] {};
        String firstName = name.length > 0 ? name[0] : "";
        String lastName = name.length > 1 ? name[1] : "";

        // Login with Twitter action
        if ( "login".equals(context) ) {
            OAuth2AccessToken jwtToken = loginService.socialLogin(socialId, email, firstName, lastName, dto.getRoles(), SocialProvider.TWITTER, response);
            return ResponseEntity.ok(jwtToken);
        }
        // Connect Twitter account action
        else if ( "link".equals(context) ) {
            if ( authUser == null ) {
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body("bad.request");
            }

            boolean hasConflict = userService
                    .findSocialUser(email, socialId)
                    .map(User::getId)
                    .filter(id -> !id.equals(authUser.getId()))
                    .isPresent();

            if ( hasConflict ) {
                return ResponseEntity
                        .status(HttpStatus.CONFLICT)
                        .body("social.twitter.user.conflict");
            }

            userService.updateUserSocialDetails(authUser.getUsername(), email, socialId, SocialProvider.TWITTER);
            return ResponseEntity.ok("");
        }

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body("bad.request");
    }
}