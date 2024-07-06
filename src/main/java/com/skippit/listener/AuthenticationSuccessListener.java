package com.skippit.listener;

import com.skippit.model.user.User;
import com.skippit.security.model.AuthUser;
import com.skippit.service.user.UserService;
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
				event.getAuthentication() instanceof UsernamePasswordAuthenticationToken authentication &&
                authentication.getPrincipal() instanceof AuthUser authUser
		) {
            User user = userService.findOne(authUser.getId());
			ZonedDateTime insertedAt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(event.getTimestamp()), ZoneId.of("UTC"));
			if ( user != null ) {
				user.setLastLogin(insertedAt);
				userService.save(user);
			}
		}
	}
}
