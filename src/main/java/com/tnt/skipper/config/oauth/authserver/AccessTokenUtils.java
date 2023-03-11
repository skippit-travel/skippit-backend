//package com.tnt.skipper.config.oauth.authserver;
//
//import lombok.Setter;
//import org.springframework.security.jwt.Jwt;
//import org.springframework.security.jwt.JwtHelper;
//import org.springframework.security.oauth2.common.DefaultOAuth2AccessToken;
//import org.springframework.security.oauth2.common.OAuth2AccessToken;
//import org.springframework.security.oauth2.common.util.JsonParser;
//import org.springframework.security.oauth2.common.util.JsonParserFactory;
//
//import javax.servlet.http.Cookie;
//import javax.servlet.http.HttpServletResponse;
//import java.util.Calendar;
//import java.util.Map;
//
//public class AccessTokenUtils {
//	public static final String REFRESH_TOKEN = "refresh_token";
//
//	@Setter
//	private static String domain;
//
//	@Setter
//	private static Boolean secure;
//
//	@Setter
//	private static Boolean httpOnly;
//
//	/**
//	 * Private constructor to hide the public implicit one
//	 */
//	private AccessTokenUtils() {}
//
//	/**
//	 * 1. Creates the refresh token cookie
//	 * 2. Removes the refresh token from body
//	 *
//	 * @param accessTokenTmp The temporary access token created by spring security
//	 * @param response The response where we set the refresh cookie
//	 * @return The processed access token
//	 */
//	public static OAuth2AccessToken processAccessToken(OAuth2AccessToken accessTokenTmp, HttpServletResponse response) {
//
//		// Create the refresh token cookie
//		AccessTokenUtils.createRefreshTokenCookie(accessTokenTmp.getRefreshToken().getValue(), response);
//
//		// Prepare the new access token and send it back
//		return AccessTokenUtils.removeRefreshTokenFromBody(accessTokenTmp);
//	}
//
//	/**
//	 * Prepare new access token, not containing the refresh token since it's in the cookie
//	 *
//	 * @param accessTokenTmp Initial access token
//	 * @return New access token
//	 */
//	public static OAuth2AccessToken removeRefreshTokenFromBody(OAuth2AccessToken accessTokenTmp) {
//		DefaultOAuth2AccessToken accessToken = new DefaultOAuth2AccessToken(accessTokenTmp.getValue());
//		accessToken.setTokenType(accessTokenTmp.getTokenType());
//		accessToken.setScope(accessTokenTmp.getScope());
//		accessToken.setExpiration(accessTokenTmp.getExpiration());
//		accessToken.setAdditionalInformation(accessTokenTmp.getAdditionalInformation());
//		return accessToken;
//	}
//
//	/**
//	 * Set refresh token in a cookie
//	 *
//	 * @param refreshToken The refresh token
//	 * @param response The servlet response in which to add the cookie
//	 */
//	public static void createRefreshTokenCookie(String refreshToken, HttpServletResponse response) {
//
//		JsonParser objectMapper = JsonParserFactory.create();
//		Jwt jwt = JwtHelper.decode(refreshToken);
//		String claimsStr = jwt.getClaims();
//		Map<String, Object> claims = objectMapper.parseMap(claimsStr);
//
//		Integer refreshTokenExpiration = (Integer) claims.get("exp");
//		int refreshCookieExpiration = refreshTokenExpiration - (int) (Calendar.getInstance().getTimeInMillis() / 1000);
//
//		Cookie cookie = new Cookie(REFRESH_TOKEN, refreshToken);
//		cookie.setDomain(domain);
//		cookie.setSecure(secure);
//		cookie.setHttpOnly(httpOnly);
//		cookie.setMaxAge(refreshCookieExpiration);
//		// We used to have issued with CustomTokenEndpoint being ignored and not working.
//		// The problem was that the path was set to something else than "/"
//		cookie.setPath("/");
//		response.addCookie(cookie);
//	}
//
//	/**
//	 * Remove the refresh token cookie
//	 * @param response The server response from which to remove the cookie
//	 */
//	public static void removeRefreshTokenCookie(HttpServletResponse response) {
//		// Set the refresh_token cookie to the response with 0 expiration
//		Cookie cookie = new Cookie(REFRESH_TOKEN, "");
//		cookie.setDomain(domain);
//		cookie.setSecure(secure);
//		cookie.setHttpOnly(httpOnly);
//		cookie.setMaxAge(0);
//		cookie.setPath("/");
//		response.addCookie(cookie);
//	}
//}
