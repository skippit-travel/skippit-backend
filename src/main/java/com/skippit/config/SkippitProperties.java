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
    private final Web web = new Web();
    private final Security security = new Security();
    private final Email email = new Email();
    private final Messaging messaging = new Messaging();

    @Getter
    @Setter
    public static class Web {
        private String protocol;
        private String domain;
        private final Paths paths = new Paths();

        @Getter
        @Setter
        public static class Paths {
            private String verifyEmail;
            private String forgotPasswordChange;
            private String newsletterUnsubscribe;
        }
    }

    @Setter
    @Getter
    @NoArgsConstructor
    public static class Security {
        private String contentSecurityPolicy = "default-src 'none'; frame-ancestors 'none'";
        private final CorsConfiguration cors = new CorsConfiguration();
        private final Authentication authentication = new Authentication();
        private final Provider provider = new Provider();

        @Getter
        @NoArgsConstructor
        public static class Authentication {
            private final Jwt jwt = new Jwt();

            @Getter
            @Setter
            @NoArgsConstructor
            public static class Jwt {
                private String base64Secret;
                private long jwtTokenValidityInSeconds;
                private long refreshTokenValidityInSeconds;
                private final RefreshTokenCookie refreshTokenCookie = new RefreshTokenCookie();

                @Getter
                @Setter
                @NoArgsConstructor
                public static class RefreshTokenCookie {
                    private String domain;
                    private String sameSite = "";
                    private Boolean secure;
                    private Boolean httpOnly;
                }
            }
        }

        @Getter
        public static class Provider {
            private final Facebook facebook = new Facebook();
            private final Twitter twitter = new Twitter();
            private final Google google = new Google();

            @Getter
            @Setter
            public static class Facebook {
                private String appId;
                private String appSecret;
                private String callback;
            }

            @Getter
            @Setter
            public static class Twitter {
                private String consumerKey;
                private String consumerSecret;
                private String loginCallback;
                private String linkCallback;
            }

            @Getter
            @Setter
            public static class Google {
                private String consumerId;
                private String consumerSecret;
                private String loginCallback;
                private String linkCallback;
            }
        }
    }

    @Getter
    @Setter
    public static class Email {
        private String noreply;
    }

    @Getter
    public static class Messaging {
        private final Websocket websocket = new Websocket();

        @Getter
        @Setter
        public static class Websocket {
            private String[] allowedOrigins;
        }
    }
}
