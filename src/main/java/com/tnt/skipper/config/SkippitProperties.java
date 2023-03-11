package com.tnt.skipper.config;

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
        private String contentSecurityPolicy = "default-src 'self'; frame-src 'self' data:; script-src 'self' 'unsafe-inline' 'unsafe-eval' https://storage.googleapis.com; style-src 'self' 'unsafe-inline'; img-src 'self' data:; font-src 'self' data:";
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
