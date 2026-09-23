package com.skippit.security.config;

import com.skippit.config.SkippitProperties;
import com.skippit.security.model.jwt.TokenProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

class LocalOriginTest {
    @ParameterizedTest
    @ValueSource(strings = {"/api/user", "/authentication/token", "/authentication/refresh", "/oauth/token"})
    void onlyAllowsConfiguredOrigin(String path) throws Exception {
        var properties = new SkippitProperties();
        var cors = properties.getSecurity().getCors();
        cors.setAllowedOrigins(List.of("http://localhost:3000"));
        cors.setAllowedMethods(List.of("POST"));
        cors.setAllowCredentials(true);
        var filter = new SecurityConfig(mock(TokenProvider.class), properties).corsFilter();
        for (var origin : List.of("http://localhost:3000", "https://untrusted.example")) {
            var request = new MockHttpServletRequest("POST", path);
            request.addHeader("Origin", origin);
            var response = new MockHttpServletResponse();
            var reachedEndpoint = new AtomicBoolean();
            filter.doFilter(request, response, (req, res) -> reachedEndpoint.set(true));
            boolean trusted = origin.equals("http://localhost:3000");
            assertThat(reachedEndpoint.get()).isEqualTo(trusted);
            assertThat(response.getStatus()).isEqualTo(trusted ? 200 : 403);
        }
    }

    @Test
    void rejectsOriginPatternsTheGuardCannotEnforce() {
        var properties = new SkippitProperties();
        properties.getSecurity().getCors().setAllowedOriginPatterns(List.of("https://*.githubpreview.dev"));
        var config = new SecurityConfig(mock(TokenProvider.class), properties);
        assertThatThrownBy(config::corsFilter).isInstanceOf(IllegalStateException.class);
    }
}
