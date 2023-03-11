//package com.tnt.skipper.config.oauth.authserver;
//
//import com.tnt.skipper.config.oauth.idtoken.IdToken;
//import com.tnt.skipper.config.oauth.idtoken.TransformIdToken;
//import com.tnt.skipper.model.account.assoc.UserAccountAssoc;
//import com.tnt.skipper.repository.account.assoc.UserAccountAssocRepository;
//import org.springframework.security.oauth2.common.DefaultOAuth2AccessToken;
//import org.springframework.security.oauth2.common.OAuth2AccessToken;
//import org.springframework.security.oauth2.provider.OAuth2Authentication;
//import org.springframework.security.oauth2.provider.token.TokenEnhancer;
//
//import java.util.HashMap;
//import java.util.Map;
//
//public class CustomTokenEnhancer implements TokenEnhancer {
//
//	private final UserAccountAssocRepository userAccountAssocRepository;
//
//	/**
//	 * Constructor
//	 *
//	 */
//	public CustomTokenEnhancer(UserAccountAssocRepository userAccountAssocRepository) {
//		this.userAccountAssocRepository = userAccountAssocRepository;
//	}
//
//	@Override
//	public OAuth2AccessToken enhance(OAuth2AccessToken accessToken, OAuth2Authentication authentication) {
//		Map<String, Object> additionalInfo = new HashMap<>();
//
//		AuthUser user = (AuthUser) authentication.getPrincipal();
//		UserAccountAssoc assoc = userAccountAssocRepository.findByUserId(user.getId());
//
//		// Add id_token to jwt if idtoken scope is present
//		if ( accessToken.getScope().contains("idtoken") ) {
//			IdToken idToken = TransformIdToken.toIdToken(user);
//			idToken.setAccountComplete(assoc != null);
//			additionalInfo.put("id_token", idToken);
//		}
//
//		((DefaultOAuth2AccessToken) accessToken).setAdditionalInformation(additionalInfo);
//		return accessToken;
//	}
//}
