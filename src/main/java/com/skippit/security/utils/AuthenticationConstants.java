package com.skippit.security.utils;

public class AuthenticationConstants {
    private AuthenticationConstants() {}

    public static final String AUTHORITIES_KEY = "authorities";
    public static final String AUTHORIZATION_BEARER = "Bearer";
    public static final String GRANT_TYPE_CLIENT_CREDENTIALS = "client_credentials";
    public static final String GRANT_TYPE_REFRESH_TOKEN = "refresh_token";
    public static final String COOKIE_REFRESH_TOKEN = "refresh_token";
    public static final String CLIENT_HEADER = "X-Skippit-Client";
    public static final String NATIVE_CLIENT = "native";
    public static final String NATIVE_CLIENT_CONDITION = CLIENT_HEADER + "=" + NATIVE_CLIENT;
}
