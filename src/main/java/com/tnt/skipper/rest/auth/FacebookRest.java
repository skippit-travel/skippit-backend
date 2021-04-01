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
import com.tnt.skipper.dto.auth.FacebookDto;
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
 * Facebook Rest
 *
 * @author TnT
 */
@RestController
@RequestMapping("${skippit.rest.oauth-url}/facebook")
public class FacebookRest {

    private final UserService userService;
    private final LoginService loginService;
    private final OAuth20Service facebookService;

    /**
     * Constructor
     *
     * @param userService UserService
     * @param loginService LoginService
     * @param facebookService OAuth20Service
     */
    @Autowired
    public FacebookRest(
            UserService userService,
            LoginService loginService,
            @Qualifier("FacebookService")
            OAuth20Service facebookService
    ) {
        this.userService = userService;
        this.loginService = loginService;
        this.facebookService = facebookService;
    }

    /**
     *
     * @param authUser Logged in user
     * @param context "connect" or "link"
     * @param fbDto Facebook sing in details
     * @param response The http response where we set the refresh token cookie
     * @return The response
     * @throws InterruptedException FacebookService possible exception
     * @throws ExecutionException FacebookService possible exception
     * @throws IOException FacebookService possible exception
     */
    @PostMapping("/{context}")
    public ResponseEntity<Object> facebook(
            @CurrentUser AuthUser authUser,
            @PathVariable String context,
            @RequestBody FacebookDto fbDto,
            HttpServletResponse response
    ) throws InterruptedException, ExecutionException, IOException
    {

        String fields = "link".equals(context) ? "id,email" : "id,email,first_name,last_name";

        // Call facebook
        OAuth2AccessToken accessToken = new OAuth2AccessToken(fbDto.getFbAccessToken());
        OAuthRequest request = new OAuthRequest(Verb.GET, "https://graph.facebook.com/me");
        request.addQuerystringParameter("fields", fields);
        facebookService.signRequest(accessToken, request);
        Response fbUser = facebookService.execute(request);

        // Convert response to Json
        ObjectMapper mapper = new ObjectMapper();
        JsonNode fbUserJson = mapper.readValue(fbUser.getBody(), JsonNode.class);
        if ( fbUserJson.get("id") == null ) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("social.facebook.user.not.found");
        }

        String socialId = fbUserJson.get("id").asText();
        String email = fbUserJson.get("email") != null ? fbUserJson.get("email").asText() : null;
        String firstName = fbUserJson.get("first_name") != null ? fbUserJson.get("first_name").asText() : null;
        String lastName = fbUserJson.get("last_name") != null ? fbUserJson.get("last_name").asText() : null;

        // Login with Facebook action
        if ( "login".equals(context) ) {
            org.springframework.security.oauth2.common.OAuth2AccessToken jwtToken = loginService.socialLogin(
                    socialId, email, firstName, lastName, fbDto.getRoles(), SocialProvider.FACEBOOK, response
            );
            return ResponseEntity.ok(jwtToken);
        }
        // Connect Facebook account action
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
                        .body("social.facebook.user.conflict");
            }

            userService.updateUserSocialDetails(authUser.getUsername(), email, socialId, SocialProvider.FACEBOOK);
            return ResponseEntity.ok("");
        }

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body("bad.request");
    }
}