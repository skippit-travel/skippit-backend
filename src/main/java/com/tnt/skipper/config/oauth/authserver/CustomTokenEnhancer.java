package com.tnt.skipper.config.oauth.authserver;

import com.tnt.skipper.config.oauth.idtoken.IdToken;
import com.tnt.skipper.config.oauth.idtoken.TransformIdToken;
import com.tnt.skipper.model.account.business.assoc.UserBusinessAccountAssoc;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.repository.account.business.assoc.UserBusinessAccountAssocRepository;
import org.springframework.security.oauth2.common.DefaultOAuth2AccessToken;
import org.springframework.security.oauth2.common.OAuth2AccessToken;
import org.springframework.security.oauth2.provider.OAuth2Authentication;
import org.springframework.security.oauth2.provider.token.TokenEnhancer;

import java.util.HashMap;
import java.util.Map;

public class CustomTokenEnhancer implements TokenEnhancer {

	private final UserBusinessAccountAssocRepository userBusinessAccountAssocRepository;

	/**
	 * Constructor
	 *
	 */
	public CustomTokenEnhancer(UserBusinessAccountAssocRepository userBusinessAccountAssocRepository) {
		this.userBusinessAccountAssocRepository = userBusinessAccountAssocRepository;
	}

	@Override
	public OAuth2AccessToken enhance(OAuth2AccessToken accessToken, OAuth2Authentication authentication) {
		Map<String, Object> additionalInfo = new HashMap<>();

		User user = (User) authentication.getPrincipal();
		UserBusinessAccountAssoc assoc = userBusinessAccountAssocRepository.findByUserId(user.getId());

		// Add id_token to jwt if idtoken scope is present
		if ( accessToken.getScope().contains("idtoken") ) {
			IdToken idToken = TransformIdToken.toIdToken(user);
			idToken.setAccountComplete(assoc != null);
			additionalInfo.put("id_token", idToken);
		}

		((DefaultOAuth2AccessToken) accessToken).setAdditionalInformation(additionalInfo);
		return accessToken;
	}
}
