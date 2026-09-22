package com.skippit.security.utils;

import com.skippit.model.user.RefreshToken;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.web.MockHttpServletResponse;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class AccessTokenUtilsTest {
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void createsAndClearsMatchingCookiesForLocalAndProduction(boolean production) {
        AccessTokenUtils.setDomain(production ? "skippit.gr" : "");
        AccessTokenUtils.setSecure(production);
        AccessTokenUtils.setHttpOnly(true);
        AccessTokenUtils.setSameSite(production ? "" : "Lax");
        var response = new MockHttpServletResponse();
        AccessTokenUtils.createRefreshTokenCookie(RefreshToken.builder()
                .token("test-token").expiration(Instant.now().plusSeconds(3600)).build(), response);
        var cookie = response.getCookie(AuthenticationConstants.COOKIE_REFRESH_TOKEN);
        assertThat(cookie).isNotNull();
        assertThat(cookie.getDomain()).isEqualTo(production ? "skippit.gr" : null);
        assertThat(cookie.getSecure()).isEqualTo(production);
        assertThat(cookie.isHttpOnly()).isTrue();
        assertThat(cookie.getPath()).isEqualTo("/");
        assertThat(cookie.getAttribute("SameSite")).isEqualTo(production ? null : "Lax");
        assertThat(cookie.getMaxAge()).isBetween(3598, 3600);
        var logout = new MockHttpServletResponse();
        AccessTokenUtils.removeRefreshTokenCookie(logout);
        var cleared = logout.getCookie(AuthenticationConstants.COOKIE_REFRESH_TOKEN);
        assertThat(cleared).isNotNull();
        assertThat(cleared.getDomain()).isEqualTo(cookie.getDomain());
        assertThat(cleared.getPath()).isEqualTo(cookie.getPath());
        assertThat(cleared.getSecure()).isEqualTo(cookie.getSecure());
        assertThat(cleared.isHttpOnly()).isTrue();
        assertThat(cleared.getAttribute("SameSite")).isEqualTo(cookie.getAttribute("SameSite"));
        assertThat(cleared.getMaxAge()).isZero();
    }
}
