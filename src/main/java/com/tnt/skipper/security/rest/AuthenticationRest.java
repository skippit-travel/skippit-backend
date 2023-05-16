package com.tnt.skipper.security.rest;

import com.tnt.skipper.model.user.RefreshToken;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.security.model.AuthenticationError;
import com.tnt.skipper.security.model.AuthenticationResponse;
import com.tnt.skipper.security.service.AuthenticationService;
import com.tnt.skipper.security.model.jwt.JwtRequestDto;
import com.tnt.skipper.security.model.jwt.RefreshRequestDto;
import com.tnt.skipper.security.model.jwt.TokenProvider;
import com.tnt.skipper.security.utils.AccessTokenUtils;
import com.tnt.skipper.service.user.RefreshTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Controller to authenticate users.
 */
@RestController
@RequestMapping("${skippit.rest.authentication-url}")
public class AuthenticationRest {

    private final TokenProvider tokenProvider;
    private final RefreshTokenService refreshTokenService;
    private final AuthenticationService authenticationService;
    private final AuthenticationManagerBuilder authenticationManagerBuilder;

    /**
     * Constructor
     *
     * @param tokenProvider TokenProvider
     * @param refreshTokenService RefreshTokenService
     * @param authenticationService AuthenticationService
     * @param authenticationManagerBuilder AuthenticationManagerBuilder
     */
    @Autowired
    public AuthenticationRest(
            TokenProvider tokenProvider,
            RefreshTokenService refreshTokenService,
            AuthenticationService authenticationService,
            AuthenticationManagerBuilder authenticationManagerBuilder
    ) {
        this.tokenProvider = tokenProvider;
        this.refreshTokenService = refreshTokenService;
        this.authenticationService = authenticationService;
        this.authenticationManagerBuilder = authenticationManagerBuilder;
    }

    /**
     * Create access token
     *
     * @param jwtRequestDto JwtRequestDto
     * @param response HttpServletResponse
     * @return ResponseEntity<JWTToken>
     */
    @PostMapping("/token")
    public ResponseEntity<AuthenticationResponse> authorize(
            @Valid @RequestBody JwtRequestDto jwtRequestDto,
            HttpServletResponse response
    ) {
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(jwtRequestDto.getUsername(), jwtRequestDto.getPassword());
        Authentication authentication = authenticationManagerBuilder.getObject().authenticate(authenticationToken);
        SecurityContextHolder.getContext().setAuthentication(authentication);
        List<String> scopes = Arrays.asList(jwtRequestDto.getScope().split(" "));
        return authenticationService.generateJWTResponse(response, authentication, scopes);
    }

    /**
     * Use refresh_token to create new access token
     *
     * @param refreshRequestDto RefreshRequestDto
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @return ResponseEntity<JWTToken>
     */
    @PostMapping("/refresh")
    public ResponseEntity<AuthenticationResponse> refresh(
            @Valid @RequestBody RefreshRequestDto refreshRequestDto,
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        // Extract refresh token from http request
        Optional<String> token = AccessTokenUtils.getRefreshToken(request);
        if (token.isEmpty()) {
            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(AuthenticationError.of(AuthenticationError.Response.REFRESH_TOKEN_COOKIE_NOT_PRESENT.name()));
        }

        // Find the refresh token from database
        Optional<RefreshToken> refreshToken = refreshTokenService.findByToken(token.get());
        if (refreshToken.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(AuthenticationError.of(AuthenticationError.Response.REFRESH_TOKEN_NOT_FOUND.name()));
        }
        else if (!refreshTokenService.validate(refreshToken.get())) {
            return ResponseEntity
                    .status(HttpStatus.NOT_ACCEPTABLE)
                    .body(AuthenticationError.of(AuthenticationError.Response.REFRESH_TOKEN_EXPIRED.name()));
        }

        // Create the new jwt response
        List<String> scopes = Arrays.asList(refreshRequestDto.getScope().split(" "));
        User user = refreshToken.get().getUser();
        Authentication authentication = tokenProvider.getAuthentication(user.getId(), user.getCredentials().getUsername(), user.getAuthorities());
        ResponseEntity<AuthenticationResponse> responseEntity = authenticationService.generateJWTResponse(response, authentication, scopes);

        // Delete the old refresh token
        refreshTokenService.deleteByToken(refreshToken.get().getToken());
        return responseEntity;
    }

	/**
	 * On logout remove the refresh token cookie
     *
     * @param request HttpServletRequest
	 * @param response The servlet response
	 * @return The logout response
	 */
	@PostMapping("/revoke")
	public ResponseEntity<AuthenticationResponse> logout(HttpServletRequest request, HttpServletResponse response) {

        // Delete the old refresh token
        AccessTokenUtils.getRefreshToken(request)
                .flatMap(refreshTokenService::findByToken)
                .map(RefreshToken::getToken)
                .ifPresent(refreshTokenService::deleteByToken);

        // Remove the refresh token cooke
        AccessTokenUtils.removeRefreshTokenCookie(response);

        // Send the response
		return ResponseEntity.ok().build();
	}
}