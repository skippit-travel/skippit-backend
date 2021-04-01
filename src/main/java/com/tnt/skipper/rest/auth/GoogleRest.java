package com.tnt.skipper.rest.auth;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.scribejava.core.model.OAuth2AccessToken;
import com.github.scribejava.core.model.OAuthRequest;
import com.github.scribejava.core.model.Response;
import com.github.scribejava.core.model.Verb;
import com.github.scribejava.core.oauth.OAuth20Service;
import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
import com.tnt.skipper.config.oauth.resourceserver.CurrentUser;
import com.tnt.skipper.dto.auth.GoogleDto;
import com.tnt.skipper.model.user.SocialProvider;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.auth.LoginService;
import com.tnt.skipper.service.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.concurrent.ExecutionException;

/**
 * Google Authentication rest endpoints
 *
 * @author TnT
 */
@RestController
@RequestMapping(value = "${skippit.rest.oauth-url}/google")
public class GoogleRest {

    private final UserService userService;
    private final LoginService loginService;
    private final OAuth20Service googleLinkService;
    private final OAuth20Service googleConnectService;

    /**
     * Constructor
     *
     * @param userService UserService
     * @param loginService LoginService
     * @param googleLinkService OAuth20Service
     * @param googleConnectService OAuth20Service
     */
    @Autowired
    public GoogleRest(
            UserService userService,
            LoginService loginService,
            @Qualifier("GoogleLinkService") OAuth20Service googleLinkService,
            @Qualifier("GoogleConnectService") OAuth20Service googleConnectService
    ) {
        this.userService = userService;
        this.loginService = loginService;
        this.googleLinkService = googleLinkService;
        this.googleConnectService = googleConnectService;
    }

    /**
     * Get the Google authentication server url
     *
     * @return The authentication url
     */
    @GetMapping("/url")
    public ResponseEntity<Object> url(@RequestParam(value = "context") String context) {

        if ( "login".equals(context) ) {
            return ResponseEntity.ok(googleConnectService.getAuthorizationUrl());
        }
        else if ( "link".equals(context) ) {
            return ResponseEntity.ok(googleLinkService.getAuthorizationUrl());
        }
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body("oauth.google.error.context.null");
    }

    /**
     *
     * @param authUser Logged in user
     * @param context "connect" or "link"
     * @param googleDto Google sing in details
     * @param response The http response where we set the refresh token cookie
     * @return The response
     * @throws InterruptedException Google service possible exception
     * @throws ExecutionException Google service possible exception
     * @throws IOException Google service possible exception
     */
    @PostMapping("/{context}")
    public ResponseEntity<Object> google(
            @CurrentUser AuthUser authUser,
            @PathVariable String context,
            @RequestBody GoogleDto googleDto,
            HttpServletResponse response
    ) throws InterruptedException, ExecutionException, IOException {

        // Doesn't really matter if we use the connect or link service
        OAuth20Service googleService = null;
        if ( "login".equals(context) ) {
            googleService = googleConnectService;
        }
        else if ( "link".equals(context) ) {
            googleService = googleLinkService;
        }
        if ( googleService == null ) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("");
        }

        OAuth2AccessToken accessToken = googleService.getAccessToken(googleDto.getAuthenticationCode());

        OAuthRequest request = new OAuthRequest(Verb.GET, "https://www.googleapis.com/oauth2/v2/userinfo?alt=json");
        googleService.signRequest(accessToken, request);
        Response googleResponse = googleService.execute(request);

        if ( googleResponse.getCode() == 200 ) {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode googleJson = mapper.readValue(googleResponse.getBody(), JsonNode.class);
            String socialId = googleJson.get("id").asText();
            String email = googleJson.get("email").asText();
            String firstName = googleJson.get("given_name").asText();
            String lastName = googleJson.get("family_name").asText();

            // Login with Google action
            if ( "login".equals(context) ) {
                org.springframework.security.oauth2.common.OAuth2AccessToken jwtToken = loginService.socialLogin(
                        socialId, email, firstName, lastName, googleDto.getRoles(), SocialProvider.GOOGLE, response
                );
                return ResponseEntity.ok(jwtToken);
            }
            // Connect Google account action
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
                            .body("social.google.user.conflict");
                }

                User user = userService.updateUserSocialDetails(authUser.getUsername(), email, socialId, SocialProvider.GOOGLE);
                return ResponseEntity.ok(user);
            }
        }

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body("bad.request");
    }
}
