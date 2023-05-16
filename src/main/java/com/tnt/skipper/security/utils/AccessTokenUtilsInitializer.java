package com.tnt.skipper.security.utils;

import com.tnt.skipper.security.model.jwt.JwtParserFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;

/**
 * @author TnT
 */
@Service
public class AccessTokenUtilsInitializer {

    @Value("${skippit.web.domain}")
    private String domain;

    @Value("${skippit.security.authentication.jwt.refresh-token-cookie.secure}")
    private Boolean secure;

    @Value("${skippit.security.authentication.jwt.refresh-token-cookie.http-only}")
    private Boolean httpOnly;

	@PostConstruct
	public void init() {
		AccessTokenUtils.setDomain(domain);
		AccessTokenUtils.setSecure(secure);
		AccessTokenUtils.setHttpOnly(httpOnly);
        AccessTokenUtils.setJwtParser(JwtParserFactory.get());
	}
}
