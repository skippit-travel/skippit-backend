package com.tnt.skipper.config.oauth.idtoken;

import com.tnt.skipper.config.oauth.authserver.AuthUser;

public class TransformIdToken {

	/**
	 * Private constructor to hide the public implicit one
	 */
	private TransformIdToken() {}

	public static IdToken toIdToken(AuthUser user) {
		IdToken idToken = new IdToken();
		idToken.setId(user.getId());
		idToken.setName(user.getName());
		idToken.setUsername(user.getUsername());
		return idToken;
	}
}
