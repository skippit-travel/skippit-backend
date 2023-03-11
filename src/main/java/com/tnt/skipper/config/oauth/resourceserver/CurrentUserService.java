//package com.tnt.skipper.config.oauth.resourceserver;
//
//import net.minidev.json.JSONArray;
//import net.minidev.json.JSONObject;
//import org.springframework.security.core.GrantedAuthority;
//import org.springframework.security.core.authority.SimpleGrantedAuthority;
//import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
//import org.springframework.stereotype.Service;
//
//import java.util.Collection;
//import java.util.Map;
//import java.util.stream.Collectors;
//
//@Service
//public class CurrentUserService {
//
//	public AuthUser getAuthUser(String user) {
//		return null;
//	}
//
//	public AuthUser getAuthUser(JwtAuthenticationToken principal) {
//
//		Map<String, Object> claims = principal.getTokenAttributes();
//		JSONObject idToken = (JSONObject) claims.get("id_token");
//		Long id = Long.valueOf(idToken.getAsString("id"));
//		String username = idToken.getAsString("username");
//		JSONArray authoritiesArray = (JSONArray) claims.get("authorities");
//		Collection<GrantedAuthority> authorities = authoritiesArray
//				.stream()
//				.map(Object::toString)
//				.map(SimpleGrantedAuthority::new)
//				.collect(Collectors.toSet());
//
//		return new AuthUser(id, username, authorities);
//	}
//}
