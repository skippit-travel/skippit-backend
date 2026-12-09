package com.skippit.security.rest;

import tools.jackson.databind.json.JsonMapper;
import com.github.scribejava.core.model.OAuth1AccessToken;
import com.github.scribejava.core.model.OAuth1RequestToken;
import com.github.scribejava.core.model.OAuth2AccessToken;
import com.github.scribejava.core.model.OAuthRequest;
import com.github.scribejava.core.model.Response;
import com.github.scribejava.core.oauth.OAuth10aService;
import com.github.scribejava.core.oauth.OAuth20Service;
import com.skippit.config.SkippitProperties;
import com.skippit.security.model.AuthUser;
import com.skippit.security.model.GoogleDto;
import com.skippit.security.model.TwitterDto;
import com.skippit.security.service.AuthenticationService;
import com.skippit.security.service.SocialAuthService;
import com.skippit.user.AuthProvider;
import com.skippit.user.User;
import com.skippit.user.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** Callback wiring with provider-service doubles. Real provider acceptance is verified separately. */
class SocialCallbackTest {
    private static final String STATE = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJK-_0123";
    private static final String USER_INFO = "{\"id\":\"42\",\"email\":\"a@b.test\",\"name\":\"A B\",\"given_name\":\"A\",\"family_name\":\"B\"}";

    private final UserService users = mock(UserService.class);
    private final AuthenticationService authentication = mock(AuthenticationService.class);
    private final OAuth20Service googleLink = mock(OAuth20Service.class);
    private final OAuth20Service googleLogin = mock(OAuth20Service.class);
    private final OAuth10aService twitterLink = mock(OAuth10aService.class);
    private final OAuth10aService twitterLogin = mock(OAuth10aService.class);
    private final SocialAuthService socialAuth = new SocialAuthService(users, authentication);
    private final GoogleRest google = new GoogleRest(socialAuth, googleLink, googleLogin, JsonMapper.shared(), new SkippitProperties());
    private final TwitterRest twitter = new TwitterRest(socialAuth, twitterLink, twitterLogin, JsonMapper.shared(), new SkippitProperties());
    private final AuthUser user = AuthUser.builder().id(7L).username("user").build();

    @Test
    void googleUrlCarriesTheBrowserState() {
        when(googleLogin.getAuthorizationUrl(STATE)).thenReturn("login-url");
        when(googleLink.getAuthorizationUrl(STATE)).thenReturn("link-url");
        assertThat(google.url("login", STATE)).isEqualTo("login-url");
        assertThat(google.url("link", STATE)).isEqualTo("link-url");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "short", "abcdefghijklmnopqrstuvwxyzABCDEFGHIJK-_012=", "abcdefghijklmnopqrstuvwxyzABCDEFGHIJK-_012/"})
    void googleUrlRejectsMissingOrMalformedState(String state) {
        assertThatThrownBy(() -> google.url("login", state))
                .isInstanceOfSatisfying(ResponseStatusException.class, e -> assertThat(e.getStatusCode().value()).isEqualTo(400));
        verifyNoInteractions(googleLogin, googleLink);
    }

    @Test
    void googleLinkExchangesWithTheLinkService() throws Exception {
        when(googleLink.getAccessToken("code")).thenReturn(new OAuth2AccessToken("access"));
        when(googleLink.execute(any(OAuthRequest.class))).thenReturn(new Response(200, "OK", Map.of(), USER_INFO));
        when(users.findBySocial(AuthProvider.GOOGLE, "42", null)).thenReturn(Optional.empty());
        var dto = new GoogleDto();
        dto.setAuthenticationCode("code");

        assertThatNoException().isThrownBy(() -> google.link(user, dto));
        verifyNoInteractions(googleLogin);
    }

    @Test
    void twitterLinkExchangesWithTheLinkService() throws Exception {
        when(twitterLink.getAccessToken(any(OAuth1RequestToken.class), eq("verifier"))).thenReturn(new OAuth1AccessToken("a", "s"));
        when(twitterLink.execute(any(OAuthRequest.class))).thenReturn(new Response(200, "OK", Map.of(), USER_INFO));
        when(users.findBySocial(AuthProvider.TWITTER, "42", "a@b.test")).thenReturn(Optional.of(existing()));

        assertThatNoException().isThrownBy(() -> twitter.link(user, twitterDto("request", "request")));
        verifyNoInteractions(twitterLogin);
    }

    private static User existing() {
        var existing = new User();
        existing.setId(7L);
        return existing;
    }

    private static TwitterDto twitterDto(String token, String oauthToken) {
        var dto = new TwitterDto();
        dto.setRoles(List.of("role.user"));
        dto.setToken(token);
        dto.setTokenSecret("secret");
        dto.setOauthToken(oauthToken);
        dto.setOauthVerifier("verifier");
        return dto;
    }
}
