package com.tnt.skipper.config.oauth;

import com.tnt.skipper.model.account.business.assoc.UserBusinessAccountAssoc;
import com.tnt.skipper.model.role.Role;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.repository.account.business.assoc.UserBusinessAccountAssocRepository;
import org.springframework.security.oauth2.common.DefaultOAuth2AccessToken;
import org.springframework.security.oauth2.common.OAuth2AccessToken;
import org.springframework.security.oauth2.provider.OAuth2Authentication;
import org.springframework.security.oauth2.provider.token.store.JwtAccessTokenConverter;

import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author TnT
 *
 */
public class CustomJwtAccessTokenConverter extends JwtAccessTokenConverter {

    private UserBusinessAccountAssocRepository userBusinessAccountAssocRepository;

    /**
     * Constructor
     *
     */
    public CustomJwtAccessTokenConverter(UserBusinessAccountAssocRepository userBusinessAccountAssocRepository) {
        this.userBusinessAccountAssocRepository = userBusinessAccountAssocRepository;
    }

    @Override
    public OAuth2AccessToken enhance(OAuth2AccessToken accessToken, OAuth2Authentication authentication) {
        Map<String, Object> additionalInfo = new HashMap<>();

        User user = (User) authentication.getPrincipal();
        UserBusinessAccountAssoc assoc = userBusinessAccountAssocRepository.findByUserId(user.getId());

        additionalInfo.put("firstName", user.getUserDetails().getFirstName());
        additionalInfo.put("lastName", user.getUserDetails().getLastName());
        additionalInfo.put("passwordLastChanged", user.getPasswordLastChanged().toString());
        if ( user.getRoles().stream().map(Role::getCode).anyMatch(Role.BUSINESS_ACCOUNT::equals) ) {
            additionalInfo.put("accountComplete", assoc != null);
        }

        ((DefaultOAuth2AccessToken) accessToken).setAdditionalInformation(additionalInfo);
        return super.enhance(accessToken, authentication);
    }
}