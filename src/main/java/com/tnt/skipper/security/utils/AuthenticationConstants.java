package com.tnt.skipper.security.utils;

/**
 * @author TnT
 */
public class AuthenticationConstants {

    /**
     * Private constructor to hide the public implicit one
     */
    private AuthenticationConstants() {}

    public static final String AUTHORITIES_KEY = "authorities";
    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String AUTHORIZATION_BEARER = "Bearer";
    public static final String GRANT_TYPE_CLIENT_CREDENTIALS = "client_credentials";
    public static final String GRANT_TYPE_REFRESH_TOKEN = "refresh_token";
    public static final String COOKIE_REFRESH_TOKEN = "refresh_token";

}
