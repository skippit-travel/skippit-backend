package com.skippit.security.config;

import com.skippit.config.SkippitProperties;
import com.skippit.model.user.RefreshToken;
import com.skippit.security.model.jwt.TokenProvider;
import com.skippit.security.rest.AuthenticationRest;
import com.skippit.security.service.AuthenticationService;
import com.skippit.security.utils.AccessTokenUtils;
import com.skippit.service.message.ErrorService;
import com.skippit.service.user.RefreshTokenService;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.Instant;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.containsStringIgnoringCase;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** The real security filter chain in front of the authentication controller. */
@WebMvcTest(controllers = AuthenticationRest.class, properties = {
        "spring.profiles.active=dev",
        "skippit.security.cors.allowed-origins=https://app.phase4.test",
})
@Import({SecurityConfig.class, AuthenticationRoutingTest.Properties.class})
class AuthenticationRoutingTest {
    private static final String FRONTEND = "https://app.phase4.test";

    @EnableConfigurationProperties(SkippitProperties.class)
    static class Properties {}

    @Autowired MockMvc mvc;
    @MockBean TokenProvider tokenProvider;
    @MockBean RefreshTokenService refreshTokens;
    @MockBean AuthenticationService authenticationService;
    @MockBean ErrorService errorService;

    @BeforeEach
    void cookieSettings() {
        AccessTokenUtils.setDomain("");
        AccessTokenUtils.setSecure(true);
        AccessTokenUtils.setHttpOnly(true);
        AccessTokenUtils.setSameSite("Lax");
        when(refreshTokens.findByToken(any())).thenReturn(Optional.of(
                RefreshToken.builder().token("old").expiration(Instant.now().plusSeconds(60)).build()));
    }

    @Test
    void revokesFromTheCanonicalFrontend() throws Exception {
        mvc.perform(revoke().header("Origin", FRONTEND).header("X-Skippit-Request", "1"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", FRONTEND))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"))
                .andExpect(header().string("Set-Cookie", containsString("refresh_token=;")));
        verify(refreshTokens).deleteByToken("old");
    }

    @ParameterizedTest(name = "origin={0} marker={1} contentType={2}")
    @CsvSource(nullValues = "-", value = {
            "https://app.phase4.test, -, application/json",
            "https://evil.test,       1, application/json",
            "https://api.phase4.test, 1, application/json",
            "https://evil.test,       -, application/x-www-form-urlencoded",
            "null,                    1, application/json",
    })
    void rejectedRequestsNeitherRevokeNorSetCookies(String origin, String marker, String contentType) throws Exception {
        var request = revoke().header("Origin", origin).contentType(contentType);
        if (marker != null) request.header("X-Skippit-Request", marker);
        mvc.perform(request)
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Set-Cookie"));
        verify(refreshTokens, never()).deleteByToken(any());
    }

    @Test
    void guardsSameOriginRequestsThatCorsIgnores() throws Exception {
        mvc.perform(post("https://api.phase4.test/authentication/revoke")
                        .cookie(new Cookie("refresh_token", "old"))
                        .header("Origin", "https://api.phase4.test")
                        .header("X-Skippit-Request", "1"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Set-Cookie"));
        verify(refreshTokens, never()).deleteByToken(any());
    }

    @ParameterizedTest
    @CsvSource({
            "POST, /authentication/token", "POST, /authentication/refresh", "POST, /authentication/revoke",
            "POST, /authentication/register", "PUT, /authentication/confirm", "POST, /authentication/forgot",
            "PUT, /authentication/forgot", "POST, /authentication/google/url", "POST, /authentication/google/login",
            "POST, /authentication/google/link", "POST, /authentication/twitter/url", "POST, /authentication/twitter/login",
            "POST, /authentication/twitter/link", "POST, /authentication/facebook/login", "POST, /authentication/facebook/link",
    })
    void everyAuthenticationMutationRequiresTheMarker(String method, String path) throws Exception {
        mvc.perform(request(org.springframework.http.HttpMethod.valueOf(method), path).header("Origin", FRONTEND))
                .andExpect(status().isForbidden());
    }

    @Test
    void preflightNeedsNoCookieOrMarker() throws Exception {
        mvc.perform(options("/authentication/refresh")
                        .header("Origin", FRONTEND)
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "content-type,x-skippit-request"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", FRONTEND))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
    }

    @Test
    void preflightAllowsTheTimezoneHeader() throws Exception {
        mvc.perform(options("/api/user/bookings")
                        .header("Origin", FRONTEND)
                        .header("Access-Control-Request-Method", "PUT")
                        .header("Access-Control-Request-Headers", "authorization,timezone"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Headers", containsStringIgnoringCase("timezone")));
        mvc.perform(options("/api/user/bookings")
                        .header("Origin", FRONTEND)
                        .header("Access-Control-Request-Method", "GET")
                        .header("Access-Control-Request-Headers", "x-unlisted"))
                .andExpect(status().isForbidden());
    }

    @Test
    void refreshCookieAloneDoesNotAuthenticateApiMutations() throws Exception {
        mvc.perform(post("/api/settings/personal/name")
                        .cookie(new Cookie("refresh_token", "old"))
                        .header("Origin", FRONTEND)
                        .header("X-Skippit-Request", "1"))
                .andExpect(status().isForbidden());
    }

    private MockHttpServletRequestBuilder revoke() {
        return post("/authentication/revoke").cookie(new Cookie("refresh_token", "old"));
    }
}
