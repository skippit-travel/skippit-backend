package com.tnt.skipper.listener;

import com.tnt.skipper.config.oauth.authserver.AuthUser;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * @author TnT
 */
@Service
public class AuthenticationSuccessListener implements ApplicationListener<AuthenticationSuccessEvent> {

	private final UserService userService;

	/**
	 * Constructor
	 *
	 * @param userService UserService
	 */
	@Autowired
	public AuthenticationSuccessListener(UserService userService) {
		this.userService = userService;
	}

	@Override
	public void onApplicationEvent(AuthenticationSuccessEvent event) {
		if (
				event.getAuthentication() instanceof  UsernamePasswordAuthenticationToken &&
				event.getAuthentication().getPrincipal() instanceof AuthUser
		) {
			AuthUser user = (AuthUser) event.getAuthentication().getPrincipal();
			User dbUser = userService.findOne(user.getId());
			ZonedDateTime insertedAt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(event.getTimestamp()), ZoneId.of("UTC"));
			if ( dbUser != null ) {
				dbUser.setLastLogin(insertedAt);
				userService.save(dbUser);
			}
		}
	}
}
