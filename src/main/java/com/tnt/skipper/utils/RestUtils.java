package com.tnt.skipper.utils;

import com.tnt.skipper.security.model.AuthUser;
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
	 * Does user have permission ADMIN_AUTHORITY
	 *
	 * @param user The AuthUser to check
	 * @return Is the user admin
	 */
	public static boolean isAdmin(AuthUser user) {
		return user.getAuthorities()
				.stream()
				.anyMatch(a -> a.getAuthority().equals(PermissionEnum.ADMIN_AUTHORITY.toString()));
	}

    /**
     * Does user have permission BUSINESS_AUTHORITY
     *
     * @param user The AuthUser to check
     * @return Is the user business
     */
    public static boolean isBusiness(AuthUser user) {
        return user.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals(PermissionEnum.BUSINESS_AUTHORITY.toString()));
    }
}
