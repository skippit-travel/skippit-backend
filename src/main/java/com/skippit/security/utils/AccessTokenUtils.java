package com.skippit.security.utils;

import com.skippit.model.user.RefreshToken;
import io.jsonwebtoken.JwtParser;
import lombok.Getter;
import lombok.Setter;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Optional;

/**
 * @author TnT
 */
public class AccessTokenUtils {

	@Setter
	private static String domain;

	@Setter
	private static Boolean secure;

	@Setter
	private static Boolean httpOnly;

    @Setter
    private static String sameSite;

    @Setter
    @Getter
    private static JwtParser jwtParser;

	/**
	 * Private constructor to hide the public implicit one
	 */
	private AccessTokenUtils() {}

    /**
     * Set refresh token in a cookie
     *
     * @param refreshToken RefreshToken
     * @param response HttpServletResponse
     */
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
        // We used to have issues with CustomTokenEndpoint being ignored and not working.
        // The problem was that the path was set to something else than "/"
        cookie.setPath("/");
        response.addCookie(cookie);
    }

	/**
	 * Remove the refresh token cookie
	 * @param response The server response from which to remove the cookie
	 */
	public static void removeRefreshTokenCookie(HttpServletResponse response) {
		// Set the refresh_token cookie to the response with 0 expiration
		Cookie cookie = new Cookie(AuthenticationConstants.COOKIE_REFRESH_TOKEN, "");
		if (domain != null && !domain.isBlank()) cookie.setDomain(domain);
		cookie.setSecure(secure);
		cookie.setHttpOnly(httpOnly);
        if (sameSite != null && !sameSite.isBlank()) cookie.setAttribute("SameSite", sameSite);
		cookie.setMaxAge(0);
		cookie.setPath("/");
		response.addCookie(cookie);
	}

    /**
     * Check if there is a refresh token cookie set
     *
     * @param request HttpServletRequest
     * @return boolean
     */
    public static boolean hasRefreshToken(HttpServletRequest request) {
        return Optional.ofNullable(request.getCookies())
                .stream()
                .flatMap(Arrays::stream)
                .map(Cookie::getName)
                .anyMatch(AuthenticationConstants.COOKIE_REFRESH_TOKEN::equals);
    }

    /**
     * Get the refresh token
     *
     * @param request HttpServletRequest
     * @return String
     */
    public static Optional<String> getRefreshToken(HttpServletRequest request) {
        return Optional.ofNullable(request.getCookies())
                .stream()
                .flatMap(Arrays::stream)
                .filter(cookie -> AuthenticationConstants.COOKIE_REFRESH_TOKEN.equals(cookie.getName()))
                .map(Cookie::getValue)
                .findFirst();
    }
}
