//package com.tnt.skipper.config.oauth.authserver;
//
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
//
//import javax.annotation.PostConstruct;
//
//@Service
//public class AccessTokenUtilsInitializer {
//
//	@Value("${skippit.web.domain}")
//	private String domain;
//
//	@Value("${skippit.oauth2.authorization-server.refresh-token-cookie.secure}")
//	private Boolean secure;
//
//	@Value("${skippit.oauth2.authorization-server.refresh-token-cookie.http-only}")
//	private Boolean httpOnly;
//
//	@PostConstruct
//	public void init() {
//		AccessTokenUtils.setDomain(domain);
//		AccessTokenUtils.setSecure(secure);
//		AccessTokenUtils.setHttpOnly(httpOnly);
//	}
//}
