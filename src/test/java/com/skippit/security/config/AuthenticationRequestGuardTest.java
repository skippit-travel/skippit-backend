package com.skippit.security.config;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;

class AuthenticationRequestGuardTest {
    private final AuthenticationRequestGuard guard = new AuthenticationRequestGuard(List.of("https://app.phase4.test", "http://localhost:3000"), false);

    @ParameterizedTest(name = "{0} {1} marker={2} origin={3} -> {4}")
    @CsvSource(nullValues = "-", value = {
            "POST, /authentication/token,   1,     https://app.phase4.test,      true",
            "PUT,  /authentication/confirm, 1,     http://localhost:3000,        true",
            "POST, /authentication/token,   -,     https://app.phase4.test,      false",
            "POST, /authentication/token,   true,  https://app.phase4.test,      false",
            "POST, /authentication/token,   1,     -,                            false",
            "POST, /authentication/token,   1,     null,                         false",
            "POST, /authentication/token,   1,     https://api.phase4.test,      false",
            "POST, /authentication/token,   1,     https://app.phase4.test/,     false",
            "POST, /authentication/token,   1,     http://app.phase4.test,       false",
            "DELETE, /authentication/x,     -,     -,                            false",
            "POST, /authentication,         -,     -,                            false",
            "GET,  /authentication/token,   -,     -,                            true",
            "OPTIONS, /authentication/token, -,    https://evil.test,            true",
            "POST, /authenticationx,        -,     -,                            true",
            "POST, /api/users,              -,     -,                            true",
    })
    void acceptsOnlyMarkedRequestsFromAnExactAllowedOrigin(String method, String path, String marker, String origin, boolean allowed) throws Exception {
        var request = new MockHttpServletRequest(method, path);
        if (marker != null) request.addHeader(AuthenticationRequestGuard.MARKER_HEADER, marker);
        if (origin != null) request.addHeader("Origin", origin);
        assertThat(passes(request)).isEqualTo(allowed);
    }

    private boolean passes(MockHttpServletRequest request) throws Exception {
        var response = new MockHttpServletResponse();
        var reached = new AtomicBoolean();
        guard.doFilter(request, response, (req, res) -> reached.set(true));
        assertThat(response.getStatus()).isEqualTo(reached.get() ? 200 : 403);
        return reached.get();
    }
}
