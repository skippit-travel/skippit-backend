package com.tnt.skipper.utils;

import com.tnt.skipper.model.role.Role;
import com.tnt.skipper.model.user.User;

/**
 *
 * @author TnT
 *
 */
public class RestUtils {

	public static boolean isAdmin(User user) {
		return user.getAuthorities()
				.stream()
				.anyMatch(a -> a.getAuthority().equals(Role.ADMIN));
	}
}
