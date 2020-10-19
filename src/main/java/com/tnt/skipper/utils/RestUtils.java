package com.tnt.skipper.utils;

import com.tnt.skipper.config.oauth.resourceserver.AuthUser;
import com.tnt.skipper.model.role.PermissionEnum;

/**
 *
 * @author TnT
 *
 */
public class RestUtils {

	/**
	 * Private constructor to hide the public implicit one
	 */
	private RestUtils() {}

	/**
	 * Does user has admin ADMIN_AUTHORITY
	 *
	 * @param user The AuthUser to check
	 * @return Is the user admin
	 */
	public static boolean isAdmin(AuthUser user) {
		return user.getAuthorities()
				.stream()
				.anyMatch(a -> a.getAuthority().equals(PermissionEnum.ADMIN_AUTHORITY.toString()));
	}
}
