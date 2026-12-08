package com.skippit.config;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.web.cors.CorsConfiguration;

@Getter
@NoArgsConstructor
@ConfigurationProperties(
        prefix = "skippit",
        ignoreUnknownFields = true
)
public class SkippitProperties {

    @Getter
    private final Security security = new Security();

    @Setter
    @Getter
    @NoArgsConstructor
    public static class Security {
        @Setter
        @Getter
        private String contentSecurityPolicy = "default-src 'none'; frame-ancestors 'none'";
        @Getter
        private final CorsConfiguration cors = new CorsConfiguration();
        @Getter
        private final Authentication authentication = new Authentication();

        @NoArgsConstructor
        public static class Authentication {
            @Getter
            private final Jwt jwt = new Jwt();

            @NoArgsConstructor
            public static class Jwt {
                @Setter
                @Getter
                private String base64Secret;
                @Setter
                @Getter
                private long jwtTokenValidityInSeconds;
                @Setter
                @Getter
                private long refreshTokenValidityInSeconds;
                @Getter
                private final RefreshTokenCookie refreshTokenCookie = new RefreshTokenCookie();

                @NoArgsConstructor
                public static class RefreshTokenCookie {
                    @Setter
                    @Getter
                    private Boolean secure;
                    @Setter
                    @Getter
                    private Boolean httpOnly;
                }
            }
        }
    }
}
