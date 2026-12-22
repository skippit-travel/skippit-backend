package com.skippit.config;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.web.cors.CorsConfiguration;

import java.time.Duration;
import java.util.List;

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
    private final Booking booking = new Booking();
    private final Nausys nausys = new Nausys();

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
            private String newsletterConfirm;
            private String newsletterUnsubscribe;
            private String messages;
            private String trips;
            private String skipperListing;
            private String businessSkipperListing;
        }
    }

    @Setter
    @Getter
    @NoArgsConstructor
    public static class Security {
        private String contentSecurityPolicy = "default-src 'none'; frame-ancestors 'none'";
        private String clientAddressHeader;
        private final Cors cors = new Cors();
        private final Authentication authentication = new Authentication();
        private final Provider provider = new Provider();

        @Getter
        @Setter
        public static class Cors extends CorsConfiguration {
            public static final String ANY_LOCALHOST_PORT = "http://localhost:[*]";
            private boolean allowAnyLocalhostPort;
        }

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
            private final Apple apple = new Apple();

            @Getter
            @Setter
            public static class Facebook {
                private String appId;
                private String appSecret;
                private String callback;
                private String graphUrl;
                private String jwksUri = "https://limited.facebook.com/.well-known/oauth/openid/jwks/";
                private String issuer = "https://www.facebook.com";
            }

            @Getter
            @Setter
            public static class Twitter {
                private String consumerKey;
                private String consumerSecret;
                private String loginCallback;
                private String linkCallback;
                private String apiUrl;
                private String authorizationUrl;
            }

            @Getter
            @Setter
            public static class Google {
                private String consumerId;
                private String consumerSecret;
                private String loginCallback;
                private String linkCallback;
                private String authorizationUrl;
                private String tokenUrl;
                private String userinfoUrl;
                private String jwksUri = "https://www.googleapis.com/oauth2/v3/certs";
                private List<String> issuers = List.of("https://accounts.google.com", "accounts.google.com");
                private List<String> audiences = List.of();
            }

            @Getter
            @Setter
            public static class Apple {
                private String jwksUri = "https://appleid.apple.com/auth/keys";
                private String issuer = "https://appleid.apple.com";
                private List<String> audiences = List.of();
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
        private final UnreadEmail unreadEmail = new UnreadEmail();

        @Getter
        @Setter
        public static class Websocket {
            private String[] allowedOrigins;
        }

        @Getter
        @Setter
        public static class UnreadEmail {
            private Duration delay;
        }
    }

    @Getter
    public static class Booking {
        private final RequestExpiry requestExpiry = new RequestExpiry();

        @Getter
        @Setter
        public static class RequestExpiry {
            private Duration age;
            private Duration unpaidInstantAge;
        }
    }

    @Getter
    public static class Nausys {
        private final Bookings bookings = new Bookings();

        @Getter
        @Setter
        public static class Bookings {
            private boolean enabled;
        }
    }
}
