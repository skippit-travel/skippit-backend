package com.skippit.security.config;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;

class AuthenticationRequestGuardTest {
    private final AuthenticationRequestGuard guard = new AuthenticationRequestGuard(List.of("https://app.phase4.test", "http://localhost:3000"));

    @ParameterizedTest(name = "{0} {1} marker={2} origin={3} referer={4} -> {5}")
    @CsvSource(nullValues = "-", value = {
            "POST, /authentication/token,   1,     https://app.phase4.test,  -,                                    true",
            "POST, /authentication/token,   1,     http://localhost:3000,    -,                                    true",
            "PUT,  /authentication/confirm, 1,     -,                        https://app.phase4.test/auth/verify,  true",
            "POST, /authentication/refresh, 1,     -,                        HTTPS://App.Phase4.test/x?y=1,        true",
            "POST, /authentication/token,   -,     https://app.phase4.test,  -,                                    false",
            "POST, /authentication/token,   true,  https://app.phase4.test,  -,                                    false",
            "POST, /authentication/token,   1,     -,                        -,                                    false",
            "POST, /authentication/token,   1,     null,                     https://app.phase4.test/,             false",
            "POST, /authentication/token,   1,     https://evil.test,        https://app.phase4.test/,             false",
            "POST, /authentication/token,   1,     https://api.phase4.test,  -,                                    false",
            "POST, /authentication/token,   1,     https://app.phase4.test/, -,                                    false",
            "POST, /authentication/token,   1,     http://app.phase4.test,   -,                                    false",
            "POST, /authentication/token,   1,     https://app.phase4.test:8443, -,                                false",
            "POST, /authentication/revoke,  1,     -,                        not a url,                            false",
            "POST, /authentication/revoke,  1,     -,                        https://user@app.phase4.test/,        false",
            "POST, /authentication/revoke,  1,     -,                        ftp://app.phase4.test/,               false",
            "POST, /authentication,         -,     -,                        -,                                    false",
            "DELETE, /authentication/x,     -,     -,                        -,                                    false",
            "GET,  /authentication/token,   -,     -,                        -,                                    true",
            "HEAD, /authentication/token,   -,     -,                        -,                                    true",
            "OPTIONS, /authentication/token, -,    https://evil.test,        -,                                    true",
            "POST, /authenticationx,        -,     -,                        -,                                    true",
            "POST, /api/users,              -,     -,                        -,                                    true",
    })
    void acceptsOnlyMarkedRequestsFromAnExactAllowedSource(String method, String path, String marker, String origin, String referer, boolean allowed) throws Exception {
        var request = new MockHttpServletRequest(method, path);
        if (marker != null) request.addHeader(AuthenticationRequestGuard.MARKER_HEADER, marker);
        if (origin != null) request.addHeader("Origin", origin);
        if (referer != null) request.addHeader("Referer", referer);
        assertThat(passes(request)).isEqualTo(allowed);
    }

    @ParameterizedTest
    @CsvSource({"X-Skippit-Request", "Origin", "Referer"})
    void rejectsRepeatedHeaders(String repeated) throws Exception {
        var request = new MockHttpServletRequest("POST", "/authentication/token");
        request.addHeader(AuthenticationRequestGuard.MARKER_HEADER, "1");
        if (!repeated.equals("Referer")) request.addHeader("Origin", "https://app.phase4.test");
        request.addHeader(repeated, repeated.equals(AuthenticationRequestGuard.MARKER_HEADER) ? "1" : "https://app.phase4.test");
        if (repeated.equals("Referer")) request.addHeader("Referer", "https://app.phase4.test/");
        assertThat(passes(request)).isFalse();
    }

    private boolean passes(MockHttpServletRequest request) throws Exception {
        var response = new MockHttpServletResponse();
        var reached = new AtomicBoolean();
        guard.doFilter(request, response, (req, res) -> reached.set(true));
        assertThat(response.getStatus()).isEqualTo(reached.get() ? 200 : 403);
        return reached.get();
    }
}
