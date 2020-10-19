package com.tnt.skipper.config.oauth.authserver;

import com.tnt.skipper.config.oauth.idtoken.IdToken;
import com.tnt.skipper.model.user.User;

public class TransformIdToken {

	/**
	 * Private constructor to hide the public implicit one
	 */
	private TransformIdToken() {}

	public static IdToken toIdToken(User user) {
		IdToken idToken = new IdToken();
		idToken.setId(user.getId());
		idToken.setName(user.getName());
		idToken.setUsername(user.getEmail());
		return idToken;
	}
}
