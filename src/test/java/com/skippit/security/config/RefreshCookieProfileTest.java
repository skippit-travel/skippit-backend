package com.skippit.security.config;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.env.SystemEnvironmentPropertySource;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Effective cookie and origin settings per profile, loaded the way the application loads them. */
class RefreshCookieProfileTest {
    private static final String COOKIE = "skippit.security.authentication.jwt.refresh-token-cookie.";

    @Configuration
    static class Empty {}

    @ParameterizedTest(name = "{0}")
    @CsvSource(nullValues = "-", value = {
            "default, '',             Lax, true,  https://localhost",
            "dev,     '',             Lax, false, http://localhost:3000",
            "prod,    skippit.gr,     '',  true,  https://skippit.gr",
            "stag,    stg.skippit.gr, '',  true,  https://stg.skippit.gr",
    })
    void profilesKeepTheAgreedCookieAndOrigins(String profile, String domain, String sameSite, boolean secure, String origins) {
        Environment env = environment(profile, Map.of());
        assertThat(env.getProperty(COOKIE + "domain")).isEqualTo(domain);
        assertThat(env.getProperty(COOKIE + "same-site")).isEqualTo(sameSite);
        assertThat(env.getProperty(COOKIE + "secure", Boolean.class)).isEqualTo(secure);
        assertThat(env.getProperty(COOKIE + "http-only", Boolean.class)).isTrue();
        assertThat(env.getProperty("skippit.security.authentication.jwt.refresh-token-validity-in-seconds")).isEqualTo("604800");
        assertThat(env.getProperty("skippit.security.cors.allowed-origins")).isEqualTo(origins);
        assertThat(env.getProperty("skippit.messaging.websocket.allowed-origins")).isEqualTo(origins);
        assertThat(env.getProperty("server.forward-headers-strategy")).isEqualTo("none");
    }

    @org.junit.jupiter.api.Test
    void operatorEnvironmentWinsOverTheProfile() {
        Environment env = environment("prod", Map.of("SKIPPIT_SECURITY_AUTHENTICATION_JWT_REFRESHTOKENCOOKIE_DOMAIN", "api.skippit.gr"));
        assertThat(env.getProperty(COOKIE + "domain")).isEqualTo("api.skippit.gr");
    }

    private static Environment environment(String profile, Map<String, Object> osEnvironment) {
        var env = new StandardEnvironment();
        env.getPropertySources().replace(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME,
                new SystemEnvironmentPropertySource(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME, osEnvironment));
        try (var context = new SpringApplicationBuilder(Empty.class)
                .environment(env)
                .web(WebApplicationType.NONE)
                .logStartupInfo(false)
                .run("--spring.profiles.active=" + profile, "--spring.main.banner-mode=off")) {
            return context.getEnvironment();
        }
    }
}
