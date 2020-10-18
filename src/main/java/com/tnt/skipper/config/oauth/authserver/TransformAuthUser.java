package com.tnt.skipper.config.oauth.authserver;

import com.tnt.skipper.config.oauth.authid.AuthId;
import com.tnt.skipper.model.user.User;

public class TransformAuthUser {

	/**
	 * Private constructor to hide the public implicit one
	 */
	private TransformAuthUser() {}

	public static AuthId toAuthId(User user) {
		AuthId authId = new AuthId();
		authId.setId(user.getId());
		authId.setName(user.getName());
		authId.setUsername(user.getEmail());
		return authId;
	}
}
