package com.tnt.skipper.config.oauth.authserver;

import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.user.UserService;
import net.minidev.json.JSONArray;
import net.minidev.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Primary
@Service
public class CustomUserDetailsService implements UserDetailsService {

	private final UserService userService;

	@Autowired
	public CustomUserDetailsService(UserService userService) {
		this.userService = userService;
	}

	@Override
	// TODO: probably return AuthUser instead of User
	public UserDetails loadUserByUsername(String username) {

		Optional<User> user = userService
				.findByEmail(username);

		if ( user.isPresent() ) {
			return user.get();
		}

		throw new UsernameNotFoundException("User with email: " + username + " not found!");
	}

	public User getAuthUser(String user) {
		return null;
	}

	public User getAuthUser(JwtAuthenticationToken principal) {

		Map<String, Object> claims = principal.getTokenAttributes();
		JSONObject idToken = (JSONObject) claims.get("id_token");
		Long id = Long.valueOf(idToken.getAsString("id"));
		String username = idToken.getAsString("username");
		JSONArray authoritiesArray = (JSONArray) claims.get("authorities");
		Collection<GrantedAuthority> authorities = authoritiesArray
				.stream()
				.map(Object::toString)
				.map(SimpleGrantedAuthority::new)
				.collect(Collectors.toSet());

		User user = new User();
		user.setId(id);
		user.setEmail(username);
		user.setAuthorities(authorities);
		return user;

//		AuthId authId = new AuthId();
//		authId.setId(id);
//		authId.setUsername(username);
//		return authId;

//		Collection<GrantedAuthority> authorities = Stream.ofNullable((JSONArray) claims.get("authorities"))
//				.map(Object::toString)
//				.map(SimpleGrantedAuthority::new)
//				.collect(Collectors.toSet());
	}
}
