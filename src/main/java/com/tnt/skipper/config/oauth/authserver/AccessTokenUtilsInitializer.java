package com.tnt.skipper.config.oauth.authserver;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;

@Service
public class AccessTokenUtilsInitializer {

	@Value("${skippit.oauth2.authorization-server.refresh-token-cookie.secure}")
	private Boolean secure;

	@PostConstruct
	public void init() {
		AccessTokenUtils.setSecure(secure);
	}
}
