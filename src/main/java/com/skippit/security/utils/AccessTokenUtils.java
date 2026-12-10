package com.skippit.security.utils;

import com.skippit.user.RefreshToken;
import lombok.Setter;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Optional;

public class AccessTokenUtils {
    @Setter
    private static String domain;

    @Setter
    private static Boolean secure;

    @Setter
    private static Boolean httpOnly;

    @Setter
    private static String sameSite;

    private AccessTokenUtils() {}

    public static void createRefreshTokenCookie(RefreshToken refreshToken, HttpServletResponse response) {
        int refreshCookieExpiration = (int) refreshToken.getExpiration()
                .minus(Instant.now().getEpochSecond(), ChronoUnit.SECONDS)
                .getEpochSecond();

        Cookie cookie = new Cookie(AuthenticationConstants.COOKIE_REFRESH_TOKEN, refreshToken.getToken());
        if (domain != null && !domain.isBlank()) cookie.setDomain(domain);
        cookie.setSecure(secure);
        cookie.setHttpOnly(httpOnly);
        if (sameSite != null && !sameSite.isBlank()) cookie.setAttribute("SameSite", sameSite);
        cookie.setMaxAge(refreshCookieExpiration);
        // The cookie path must stay "/": any other path stopped the token endpoint from receiving it
        cookie.setPath("/");
        response.addCookie(cookie);
    }

    public static void removeRefreshTokenCookie(HttpServletResponse response) {
        Cookie cookie = new Cookie(AuthenticationConstants.COOKIE_REFRESH_TOKEN, "");
        if (domain != null && !domain.isBlank()) cookie.setDomain(domain);
        cookie.setSecure(secure);
        cookie.setHttpOnly(httpOnly);
        if (sameSite != null && !sameSite.isBlank()) cookie.setAttribute("SameSite", sameSite);
        cookie.setMaxAge(0);
        cookie.setPath("/");
        response.addCookie(cookie);
    }

    public static boolean isNativeClient(HttpServletRequest request) {
        // browsers always send Origin on writes and cannot remove it, so browser script can never switch to native mode
        return request.getHeader("Origin") == null
                && AuthenticationConstants.NATIVE_CLIENT.equals(request.getHeader(AuthenticationConstants.CLIENT_HEADER));
    }

    public static Optional<String> getRefreshToken(HttpServletRequest request) {
        return Optional.ofNullable(request.getCookies())
                .stream()
                .flatMap(Arrays::stream)
                .filter(cookie -> AuthenticationConstants.COOKIE_REFRESH_TOKEN.equals(cookie.getName()))
                .map(Cookie::getValue)
                .findFirst();
    }
}
