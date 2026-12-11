package com.skippit.security.rest;

import com.skippit.security.model.AuthUser;
import com.skippit.security.model.AuthenticationError;
import com.skippit.security.model.AuthenticationResponse;
import com.skippit.security.model.RateLimit;
import com.skippit.security.model.jwt.JwtRequestDto;
import com.skippit.security.model.jwt.RefreshRequestDto;
import com.skippit.security.model.jwt.RevokeRequestDto;
import com.skippit.security.service.AuthenticationService;
import com.skippit.security.service.RateLimiter;
import com.skippit.security.utils.AccessTokenUtils;
import com.skippit.security.utils.AuthenticationConstants;
import com.skippit.user.RefreshToken;
import com.skippit.user.RefreshTokenService;
import com.skippit.user.User;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/authentication")
public class AuthenticationRest {
    private final RefreshTokenService refreshTokenService;
    private final AuthenticationService authenticationService;
    private final AuthenticationManagerBuilder authenticationManagerBuilder;
    private final RateLimiter rateLimiter;

    public AuthenticationRest(
            RefreshTokenService refreshTokenService,
            AuthenticationService authenticationService,
            AuthenticationManagerBuilder authenticationManagerBuilder,
            RateLimiter rateLimiter
    ) {
        this.refreshTokenService = refreshTokenService;
        this.authenticationService = authenticationService;
        this.authenticationManagerBuilder = authenticationManagerBuilder;
        this.rateLimiter = rateLimiter;
    }

    @PostMapping("/token")
    public ResponseEntity<AuthenticationResponse> authorize(
            @Valid @RequestBody JwtRequestDto jwtRequestDto,
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        String email = jwtRequestDto.getUsername();
        // Counted before the password check and taken back when it passes, so parallel guesses cannot slip past the limit.
        rateLimiter.checkAddress(RateLimit.FAILED_LOGINS_PER_ADDRESS, request);
        if (!rateLimiter.tryAcquire(RateLimit.FAILED_LOGINS_PER_EMAIL, email)) {
            rateLimiter.releaseAddress(RateLimit.FAILED_LOGINS_PER_ADDRESS, request);
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS);
        }
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(jwtRequestDto.getUsername(), jwtRequestDto.getPassword());
        Authentication authentication = authenticationManagerBuilder.getObject().authenticate(authenticationToken);
        rateLimiter.releaseAddress(RateLimit.FAILED_LOGINS_PER_ADDRESS, request);
        rateLimiter.release(RateLimit.FAILED_LOGINS_PER_EMAIL, email);
        SecurityContextHolder.getContext().setAuthentication(authentication);
        List<String> scopes = Arrays.asList(jwtRequestDto.getScope().split(" "));
        return authenticationService.generateJWTResponse(request, response, authentication, scopes);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthenticationResponse> refresh(
            @Valid @RequestBody RefreshRequestDto refreshRequestDto,
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        boolean nativeClient = AccessTokenUtils.isNativeClient(request);
        Optional<String> token = nativeClient
                ? Optional.ofNullable(refreshRequestDto.getRefreshToken()).filter(StringUtils::hasText)
                : AccessTokenUtils.getRefreshToken(request);
        if (token.isEmpty()) {
            AuthenticationError.Response error = nativeClient
                    ? AuthenticationError.Response.REFRESH_TOKEN_NOT_PRESENT
                    : AuthenticationError.Response.REFRESH_TOKEN_COOKIE_NOT_PRESENT;
            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(AuthenticationError.of(error.name()));
        }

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

        List<String> scopes = Arrays.asList(refreshRequestDto.getScope().split(" "));
        User user = refreshToken.get().getUser();
        if (user.isNotActive()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        AuthUser authUser = AuthUser.builder()
                .id(user.getId())
                .username(user.getCredentials().getUsername())
                .password("")
                .authorities(user.getAuthorities())
                .build();
        ResponseEntity<AuthenticationResponse> responseEntity = authenticationService.generateJWTResponse(request, response, authUser, scopes);

        refreshTokenService.deleteByToken(refreshToken.get().getToken());
        return responseEntity;
    }

    @PostMapping("/revoke")
    public ResponseEntity<AuthenticationResponse> logout(HttpServletRequest request, HttpServletResponse response) {
        AccessTokenUtils.getRefreshToken(request)
                .flatMap(refreshTokenService::findByToken)
                .map(RefreshToken::getToken)
                .ifPresent(refreshTokenService::deleteByToken);

        AccessTokenUtils.removeRefreshTokenCookie(response);

        return ResponseEntity.ok().build();
    }

    @PostMapping(value = "/revoke", headers = { AuthenticationConstants.NATIVE_CLIENT_CONDITION, "!Origin" })
    public void nativeLogout(@Valid @RequestBody RevokeRequestDto revokeRequestDto) {
        refreshTokenService.deleteByToken(revokeRequestDto.getRefreshToken());
    }
}
